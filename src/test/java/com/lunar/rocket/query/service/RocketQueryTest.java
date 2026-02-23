package com.lunar.rocket.query.service;

import com.lunar.rocket.common.model.external.RocketStatus;
import com.lunar.rocket.query.persistence.RocketProjectionRepository;
import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RocketQueryTest {

    @Mock
    private RocketProjectionRepository repository;

    @InjectMocks
    private RocketQuery rocketQuery;

    @Test
    @DisplayName("Should build Sort object correctly for descending order")
    void shouldBuildSortDescending() {
        // GIVEN
        String field = "speed";
        String dir = "desc";
        when(repository.findAll(any(Sort.class))).thenReturn(List.of());

        // WHEN
        rocketQuery.getAllRockets(field, dir);

        // THEN: Capturing the Sort object to verify its state
        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(repository).findAll(sortCaptor.capture());

        Sort capturedSort = sortCaptor.getValue();
        assertThat(capturedSort.getOrderFor(field)).isNotNull();
        assertThat(capturedSort.getOrderFor(field).getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("Should map RocketProjection to RocketStatus accurately")
    void shouldMapToResponse() {
        // GIVEN
        UUID channel = UUID.randomUUID();
        RocketProjection projection = createProjection(channel, "Falcon-9", 500L, "MARS");

        when(repository.findByChannel(channel)).thenReturn(Optional.of(projection));

        // WHEN
        Optional<RocketStatus> result = rocketQuery.getRocket(channel);

        // THEN
        assertThat(result).isPresent();
        RocketStatus status = result.get();
        assertThat(status.channel()).isEqualTo(channel);
        assertThat(status.type()).isEqualTo("Falcon-9");
        assertThat(status.speed()).isEqualTo(500L);
        assertThat(status.mission()).isEqualTo("MARS");
    }

    @Test
    @DisplayName("Should return empty Optional when repository finds nothing")
    void shouldReturnEmptyWhenNotFound() {
        // GIVEN
        UUID channel = UUID.randomUUID();
        when(repository.findByChannel(channel)).thenReturn(Optional.empty());

        // WHEN
        Optional<RocketStatus> result = rocketQuery.getRocket(channel);

        // THEN
        assertThat(result).isEmpty();
    }

    private RocketProjection createProjection(UUID channel, String type, long speed, String mission) {
        RocketProjection p = new RocketProjection();
        p.setChannel(channel);
        p.setType(type);
        p.setSpeed(speed);
        p.setMission(mission);
        p.setStatus("ACTIVE");
        p.setUpdatedAt(LocalDateTime.now());
        return p;
    }
}