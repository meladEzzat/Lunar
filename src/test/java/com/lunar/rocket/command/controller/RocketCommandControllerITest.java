package com.lunar.rocket.command.controller;

import com.lunar.rocket.common.persistence.RocketRepository;
import com.lunar.rocket.common.persistence.entity.RocketEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
class RocketCommandControllerITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RocketRepository rocketRepository;

    @Test
    @DisplayName("Full Flow: Command endpoint saves event to Database accurately")
    void fullCommandFlowTest() throws Exception {
        // GIVEN
        UUID channel = UUID.randomUUID();
        String rocketJson = """
            {
                "metadata": {
                    "channel": "%s",
                    "messageNumber": 1,
                    "messageTime": "2022-02-02T19:39:05.86337+01:00",
                    "messageType": "RocketLaunched"
                },
                "message": { 
                    "type": "Falcon-9",
                    "launchSpeed": 500,
                    "mission": "ARTEMIS"
                }
            }
            """.formatted(channel);

        // WHEN
        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rocketJson))
                .andExpect(status().isAccepted());

        List<RocketEvent> unProcessedEvents = rocketRepository.findByChannelAndProcessedOrderByMessageNumberAsc(channel, false);

        //THEN
        assertThat(unProcessedEvents).hasSize(0);

        //GIVEN
        List<RocketEvent> allEvents = rocketRepository.findByChannelAndProcessedOrderByMessageNumberAsc(channel, false);
        allEvents.addAll(rocketRepository.findByChannelAndProcessedOrderByMessageNumberAsc(channel, true));

        //THEN
        assertThat(allEvents).hasSize(1);
        RocketEvent event = allEvents.get(0);
        assertThat(event.getChannel()).isEqualTo(channel);
        assertThat(event.getMessageNumber()).isEqualTo(1L);
        assertThat(event.getEventType()).isEqualTo("RocketLaunched");
        assertThat(event.getPayload()).contains("Falcon-9");
    }
}