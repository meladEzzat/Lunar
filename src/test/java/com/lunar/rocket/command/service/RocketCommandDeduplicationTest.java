package com.lunar.rocket.command.service;

import com.lunar.rocket.common.model.MessageType;
import com.lunar.rocket.common.model.Metadata;
import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.common.persistence.RocketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class RocketCommandDeduplicationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public TestEventListener testEventListener() {
            return new TestEventListener();
        }
    }

    static class TestEventListener {
        private final List<RocketMessage> receivedEvents = new ArrayList<>();

        @EventListener
        void handle(RocketMessage event) {
            receivedEvents.add(event);
        }

        public List<RocketMessage> getReceivedEvents() {
            return receivedEvents;
        }
    }

    @Autowired
    private RocketCommand rocketCommand;

    @Autowired
    private RocketRepository repository;

    @Autowired
    private TestEventListener testListener;

    @BeforeEach
    void clean() {
        repository.deleteAll();
        testListener.getReceivedEvents().clear();
    }

    @Test
    @DisplayName("Should ignore duplicate messages based on DB unique constraint")
    void shouldHandleDuplicatesGracefully() {
        // GIVEN
        UUID channel = UUID.randomUUID();
        Metadata metadata = new Metadata(channel, 10L, OffsetDateTime.now(), MessageType.RocketSpeedIncreased);
        RocketMessage envelope = new RocketMessage(metadata, Map.of("by", 500));


        // WHEN
        assertDoesNotThrow(() -> {
            rocketCommand.processMessage(envelope);
        });

        // WHEN
        assertThrows(Exception.class, () -> {
            rocketCommand.processMessage(envelope);
        });

        // THEN
        var events = repository.findByChannelAndProcessedOrderByMessageNumberAsc(channel, false);
        assertThat(events).hasSize(1);

        // THEN
        assertThat(testListener.getReceivedEvents()).hasSize(1);
    }
}

