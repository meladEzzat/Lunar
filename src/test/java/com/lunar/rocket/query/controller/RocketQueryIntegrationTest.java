package com.lunar.rocket.query.controller;

import com.lunar.rocket.query.persistence.RocketProjectionRepository;
import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RocketQueryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RocketProjectionRepository projectionRepository;

    @BeforeEach
    void setup() {
        projectionRepository.deleteAll();
    }

    @Test
    @DisplayName("Integration: Should list all rockets sorted by speed descending")
    void shouldListRocketsSortedBySpeed() throws Exception {
        // GIVEN: Save two rockets with different speeds
        saveProjection(UUID.randomUUID(), "Falcon-1", 100L);
        saveProjection(UUID.randomUUID(), "Falcon-9", 500L);

        // WHEN & THEN: Get rockets sorted by speed desc
        mockMvc.perform(get("/rockets")
                        .param("sort", "speed")
                        .param("dir", "desc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type", is("Falcon-9"))) // Fastest first
                .andExpect(jsonPath("$[1].type", is("Falcon-1")));
    }

    @Test
    @DisplayName("Integration: Should fallback to updatedAt when invalid sort field is used")
    void shouldFallbackToUpdatedAtOnInvalidField() throws Exception {
        // GIVEN: Save one rocket
        saveProjection(UUID.randomUUID(), "Starship", 1000L);

        // WHEN & THEN: Use an illegal sort field
        mockMvc.perform(get("/rockets")
                        .param("sort", "invalidSortField")
                        .param("dir", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type", is("Starship")));
    }

    @Test
    @DisplayName("Integration: Should return 404 for non-existent rocket")
    void shouldReturn404ForMissingRocket() throws Exception {
        mockMvc.perform(get("/rockets/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    private void saveProjection(UUID channel, String type, long speed) {
        RocketProjection p = new RocketProjection();
        p.setChannel(channel);
        p.setType(type);
        p.setSpeed(speed);
        p.setStatus("ACTIVE");
        p.setUpdatedAt(LocalDateTime.now());
        p.setLastProcessedMessage(1L);
        projectionRepository.save(p);
    }
}