package com.lunar.rocket.command.controller;

import com.lunar.rocket.common.model.MessageType;
import com.lunar.rocket.common.model.Metadata;
import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.command.service.RocketCommand;
import com.lunar.rocket.query.service.RocketQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
class RocketCommandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RocketCommand rocketCommand;

    @MockitoBean
    private RocketQuery rocketService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should receive rocket message and return 202 Accepted")
    void shouldReceiveMessageAndReturnAccepted() throws Exception {
        // GIVEN
        UUID channel = UUID.randomUUID();
        Metadata metadata = new Metadata(
                channel,
                1L,
                OffsetDateTime.now(),
                MessageType.RocketLaunched
        );
        Map<String, Object> payload = Map.of("type", "Falcon-9", "launchSpeed", 500);
        RocketMessage message = new RocketMessage(metadata, payload);

        // WHEN & THEN
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(message)))
                .andExpect(status().isAccepted());

        verify(rocketCommand, times(1)).processMessage(any(RocketMessage.class));
    }

    @Test
    @DisplayName("Should return 400 Bad Request when JSON is malformed")
    void shouldReturnBadRequestOnInvalidJson() throws Exception {
        // GIVEN
        String invalidJson = "{ \"metadata\": { \"channel\": \"invalid-uuid-format\" } }";

        // WHEN & THEN
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}