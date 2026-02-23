package com.lunar.rocket.command.service;

import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.common.persistence.RocketRepository;
import com.lunar.rocket.common.persistence.entity.RocketEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class RocketCommand {

    private final RocketRepository repository;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher publisher;

    @Autowired
    public RocketCommand(RocketRepository repository, ObjectMapper objectMapper, ApplicationEventPublisher publisher) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.publisher = publisher;
    }

    @Transactional
    public void processMessage(RocketMessage envelope) {
        RocketEvent rocketEvent = new RocketEvent();
        rocketEvent.setEventType(envelope.metadata().messageType().toString());
        rocketEvent.setChannel(envelope.metadata().channel());
        rocketEvent.setMessageNumber(envelope.metadata().messageNumber());
        rocketEvent.setPayload(objectMapper.writeValueAsString(envelope.message()));
        try {
            repository.save(rocketEvent);
            publisher.publishEvent(envelope);
        } catch (DuplicateKeyException e) {
            log.warn("Duplicate message received: {} for channel: {} - Ignoring.", envelope.metadata().messageNumber(), envelope.metadata().channel());
        }catch (Exception e) {
            log.error("Error while processing RocketMessage", e);
        }
    }
}