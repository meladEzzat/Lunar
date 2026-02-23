package com.lunar.rocket.command.service;

import com.lunar.rocket.common.model.MessageType;
import com.lunar.rocket.common.model.Metadata;
import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.common.persistence.RocketRepository;
import com.lunar.rocket.common.persistence.entity.RocketEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RocketCommandTest {

    @Mock
    private RocketRepository repository;
    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private ApplicationEventPublisher publisher;

    private RocketCommand rocketCommand;

    @BeforeEach
    void setUp() {
        rocketCommand = new RocketCommand(repository, objectMapper, publisher);
    }

    @Test
    @DisplayName("Should save event and publish when message is new")
    void shouldSaveAndPublish() throws Exception {
        // GIVEN
        UUID channel = UUID.randomUUID();
        Metadata metadata = new Metadata(channel, 1L, OffsetDateTime.now(), MessageType.RocketLaunched);
        Map<String, Object> payload = Map.of("type", "Falcon-9");
        RocketMessage envelope = new RocketMessage(metadata, payload);

        when(objectMapper.writeValueAsString(payload)).thenReturn("{\"type\":\"Falcon-9\"}");

        // WHEN
        rocketCommand.processMessage(envelope);

        // THEN: verify mapping and DB call
        ArgumentCaptor<RocketEvent> eventCaptor = ArgumentCaptor.forClass(RocketEvent.class);
        verify(repository, times(1)).save(eventCaptor.capture());

        RocketEvent savedEvent = eventCaptor.getValue();
        assertThat(savedEvent.getChannel()).isEqualTo(channel);
        assertThat(savedEvent.getMessageNumber()).isEqualTo(1L);
        assertThat(savedEvent.getEventType()).isEqualTo("RocketLaunched");

        // THEN: verify event published
        verify(publisher, times(1)).publishEvent(envelope);
    }

}