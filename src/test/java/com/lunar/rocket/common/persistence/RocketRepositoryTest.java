package com.lunar.rocket.common.persistence;


import com.lunar.rocket.common.persistence.entity.RocketEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RocketRepositoryTest {

    @Autowired
    private RocketRepository rocketRepository;

    @Test
    @DisplayName("Should find unprocessed events for a specific channel ordered by message number")
    void shouldFindUnprocessedEventsInCorrectOrder() {
        // GIVEN:
        UUID targetChannel = UUID.randomUUID();
        UUID otherChannel = UUID.randomUUID();

        // Rocket A - msg #2 (unprocessed)
        saveEvent(targetChannel, 2L, false);

        // Rocket A - msg #1 (unprocessed)
        saveEvent(targetChannel, 1L, false);

        // Rocket A - msg #0 (processed)
        saveEvent(targetChannel, 0L, true);

        // Rocket B - msg #1 (unprocessed - should be ignored)
        saveEvent(otherChannel, 1L, false);

        // WHEN:
        List<RocketEvent> result = rocketRepository
                .findByChannelAndProcessedOrderByMessageNumberAsc(targetChannel, false);

        // THEN:
        assertThat(result)
                .hasSize(2)
                .extracting(RocketEvent::getMessageNumber)
                .containsExactly(1L, 2L); // containsExactly checks contents and order

        assertThat(result).allMatch(event -> event.getChannel().equals(targetChannel));

        assertThat(result).noneMatch(RocketEvent::isProcessed);
    }

    private void saveEvent(UUID channel, Long msgNum, boolean processed) {
        RocketEvent event = new RocketEvent();
        event.setChannel(channel);
        event.setMessageNumber(msgNum);
        event.setProcessed(processed);
        event.setEventType("ROCKET_LAUNCHED");
        event.setPayload("{\"speed\": 500}");
        event.setCreatedAt(LocalDateTime.now());

        rocketRepository.saveAndFlush(event);
    }
}