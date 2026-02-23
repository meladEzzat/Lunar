package com.lunar.rocket.query.controller;

import com.lunar.rocket.common.model.external.RocketStatus;
import com.lunar.rocket.query.service.RocketQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RocketQueryController.class)
class RocketQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RocketQuery rocketService;

    @Test
    @DisplayName("Should use provided sort field when it is in the allowed list")
    void shouldHandleValidSortField() throws Exception {
        // GIVEN: "speed" is in the allowedSortFields list
        mockMvc.perform(get("/rockets")
                        .param("sort", "speed")
                        .param("dir", "asc"))
                .andExpect(status().isOk());

        // THEN: Verify the service was called with "speed"
        verify(rocketService).getAllRockets(eq("speed"), eq("asc"));
    }

    @Test
    @DisplayName("Should fallback to updatedAt when an invalid sort field is provided")
    void shouldFallbackOnInvalidSortField() throws Exception {
        // GIVEN: "illegalField" is NOT in the allowed list
        mockMvc.perform(get("/rockets")
                        .param("sort", "illegalField")
                        .param("dir", "desc"))
                .andExpect(status().isOk());

        // THEN: Verify the service was called with the fallback "updatedAt"
        verify(rocketService).getAllRockets(eq("updatedAt"), eq("desc"));
    }

    @Test
    @DisplayName("Should return 200 OK when rocket exists")
    void shouldReturnRocketWhenFound() throws Exception {
        UUID channel = UUID.randomUUID();
        RocketStatus status = new RocketStatus(UUID.randomUUID(),
                "test",
                500,
                "Mars",
                "Active",
                "testig",
                LocalDateTime.now()); // Assume default constructor or builder

        when(rocketService.getRocket(channel)).thenReturn(Optional.of(status));

        mockMvc.perform(get("/rockets/" + channel))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 404 Not Found when rocket does not exist")
    void shouldReturn404WhenNotFound() throws Exception {
        UUID channel = UUID.randomUUID();

        when(rocketService.getRocket(channel)).thenReturn(Optional.empty());

        mockMvc.perform(get("/rockets/" + channel))
                .andExpect(status().isNotFound());
    }
}