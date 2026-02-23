package com.lunar.rocket.query.service;

import com.lunar.rocket.common.model.external.RocketStatus;
import com.lunar.rocket.query.persistence.RocketProjectionRepository;
import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class RocketQueryIntegrationTest {

    @Autowired
    private RocketQuery rocketQuery;

    @Autowired
    private RocketProjectionRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Should fetch all rockets sorted by speed in descending order")
    void getAllRockets_SortedBySpeedDesc() {
        // GIVEN:
        saveProjection(UUID.randomUUID(), "Falcon-1", 100L, "LEO");
        saveProjection(UUID.randomUUID(), "Falcon-9", 500L, "ISS");

        // WHEN:
        List<RocketStatus> results = rocketQuery.getAllRockets("speed", "desc");

        // THEN:
        assertThat(results).hasSize(2);
        assertThat(results.get(0).type()).isEqualTo("Falcon-9");
        assertThat(results.get(1).type()).isEqualTo("Falcon-1");
        assertThat(results.get(0).speed()).isGreaterThan(results.get(1).speed());
    }

    @Test
    @DisplayName("Should return Optional.empty if the rocket does not exist in DB")
    void getRocket_EmptyWhenRocketDoesNotExist() {
        // WHEN
        Optional<RocketStatus> result = rocketQuery.getRocket(UUID.randomUUID());

        // THEN
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should fetch a specific rocket correctly via UUID")
    void getRocket_ByChannel() {
        // GIVEN
        UUID channel = UUID.randomUUID();
        saveProjection(channel, "Starship", 1000L, "Mars");

        // WHEN
        Optional<RocketStatus> result = rocketQuery.getRocket(channel);

        // THEN
        assertThat(result).isPresent();
        assertThat(result.get().channel()).isEqualTo(channel);
        assertThat(result.get().type()).isEqualTo("Starship");
        assertThat(result.get().mission()).isEqualTo("Mars");
    }

    private void saveProjection(UUID channel, String type, long speed, String mission) {
        RocketProjection p = new RocketProjection();
        p.setChannel(channel);
        p.setType(type);
        p.setSpeed(speed);
        p.setMission(mission);
        p.setStatus("ACTIVE");
        p.setUpdatedAt(LocalDateTime.now());
        repository.saveAndFlush(p);
    }
}