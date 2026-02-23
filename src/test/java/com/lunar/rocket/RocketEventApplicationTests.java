package com.lunar.rocket;

import com.lunar.rocket.common.model.MessageType;
import com.lunar.rocket.common.model.Metadata;
import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.common.persistence.RocketRepository;
import com.lunar.rocket.query.persistence.RocketProjectionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
class RocketEventApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RocketRepository eventRepository;

    @Autowired
    private RocketProjectionRepository projectionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        projectionRepository.deleteAll();
        eventRepository.deleteAll();
    }

    @Test
    @DisplayName("E2E 1: Should process a RocketLaunched message and create a projection")
    void shouldProcessMessageAndCreateProjection() throws Exception {
        // GIVEN
        UUID channel = UUID.randomUUID();
        RocketMessage message = createLaunchMessage(channel, "Falcon-9", 500L);

        // WHEN: POST to message service
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(message)))
                .andExpect(status().isAccepted());

        // THEN: Use Awaitility to wait for the Projector to finish (Event-Driven)
        await().atMost(1, TimeUnit.SECONDS).untilAsserted(() ->
                mockMvc.perform(get("/rockets/" + channel))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.type", is("Falcon-9")))
                        .andExpect(jsonPath("$.speed", is(500)))
                        .andExpect(jsonPath("$.status", is("ACTIVE")))
        );
    }

    @Test
    @DisplayName("E2E 2: Should return 404 for a non-existent rocket")
    void shouldReturn404ForMissingRocket() throws Exception {
        // WHEN & THEN: GET non-existent UUID
        mockMvc.perform(get("/rockets/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("E2E 3: Should list all rockets with sorting after multiple messages")
    void shouldListAllRocketsWithSorting() throws Exception {
        // GIVEN: Send messages for two different rockets
        UUID rocket1 = UUID.randomUUID();
        UUID rocket2 = UUID.randomUUID();

        // Send Rocket 1 (Faster)
        mockMvc.perform(post("/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createLaunchMessage(rocket1, "Fast-Rocket", 1000L))));

        // Send Rocket 2 (Slower)
        mockMvc.perform(post("/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createLaunchMessage(rocket2, "Slow-Rocket", 100L))));

        // THEN: Wait until both are projected
        await().atMost(3, TimeUnit.SECONDS).until(() -> projectionRepository.count() == 2);

        // WHEN: GET all rockets sorted by speed descending
        mockMvc.perform(get("/rockets")
                        .param("sort", "speed")
                        .param("dir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("Fast-Rocket"))) // First element
                .andExpect(jsonPath("$[1].type", is("Slow-Rocket"))); // Second element
    }

    // Helper method to create a valid RocketMessage
    private RocketMessage createLaunchMessage(UUID channel, String type, long speed) {
        Metadata metadata = new Metadata(
                channel, 1L, OffsetDateTime.now(), MessageType.RocketLaunched);
        Map<String, Object> payload = Map.of(
                "type", type,
                "launchSpeed", speed,
                "mission", "TEST_MISSION"
        );
        return new RocketMessage(metadata, payload);
    }
}
