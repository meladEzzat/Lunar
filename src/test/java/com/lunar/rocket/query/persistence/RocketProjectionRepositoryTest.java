package com.lunar.rocket.query.persistence;

import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RocketProjectionRepositoryTest {

    @Autowired
    private RocketProjectionRepository repository;

    @Test
    @DisplayName("Should find rocket projection by its channel UUID")
    void shouldFindProjectionByChannel() {
        // GIVEN:
        UUID channel = UUID.randomUUID();
        RocketProjection projection = new RocketProjection();
        projection.setChannel(channel);
        projection.setType("Falcon-Heavy");
        projection.setSpeed(1500L);
        projection.setStatus("ACTIVE");
        projection.setUpdatedAt(LocalDateTime.now());
        projection.setLastProcessedMessage(5L);

        repository.saveAndFlush(projection);

        // WHEN:
        Optional<RocketProjection> result = repository.findByChannel(channel);

        // THEN:
        assertThat(result).isPresent();
        assertThat(result.get().getChannel()).isEqualTo(channel);
        assertThat(result.get().getType()).isEqualTo("Falcon-Heavy");
        assertThat(result.get().getSpeed()).isEqualTo(1500L);
    }

    @Test
    @DisplayName("Should return empty Optional when channel does not exist")
    void shouldReturnEmptyWhenChannelNotFound() {
        // GIVEN:
        UUID nonExistentChannel = UUID.randomUUID();

        // WHEN
        Optional<RocketProjection> result = repository.findByChannel(nonExistentChannel);

        // THEN
        assertThat(result).isEmpty();
    }
}