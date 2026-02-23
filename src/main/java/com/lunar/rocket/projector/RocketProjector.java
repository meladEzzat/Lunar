package com.lunar.rocket.projector;

import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.common.persistence.RocketRepository;
import com.lunar.rocket.common.persistence.entity.RocketEvent;
import com.lunar.rocket.projector.action.ActionRegistry;
import com.lunar.rocket.query.persistence.RocketProjectionRepository;
import com.lunar.rocket.query.persistence.entity.RocketProjection;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Slf4j
@Component
@RequiredArgsConstructor
public class RocketProjector {

    private final RocketProjectionRepository rocketProjectionRepository;
    private final RocketRepository rocketRepository;
    private final ObjectMapper objectMapper;
    private final ActionRegistry actionRegistry;

    @EventListener
    public void handle(RocketMessage message) {

        //Load or create projection
        UUID channel = message.metadata().channel();
        RocketProjection projection =
                rocketProjectionRepository.findByChannel(channel)
                        .orElseGet(() -> createEmptyProjection(channel));

        //Fetch events ordered
        List<RocketEvent> events = rocketRepository.findByChannelAndProcessedOrderByMessageNumberAsc(channel, false);

        if (events.isEmpty()) {
            return;
        }

        long lastProcessed = projection.getLastProcessedMessage();
        long expectedMessage = lastProcessed + 1;


        //Apply only new events
        Map<String, Object> payload;
        for (RocketEvent event : events) {
            if (event.getMessageNumber() == expectedMessage) {
                payload = parsePayload(event.getPayload());
                try {
                    actionRegistry.getRocketAction(event.getEventType()).execute(projection, payload);
                    event.setProcessed(true);
                    expectedMessage++;
                } catch (Exception e) {
                    log.error("Error:: ",  e);
                }
            }
        }

        //Update checkpoint
        projection.setLastProcessedMessage(expectedMessage-1);
        projection.setUpdatedAt(LocalDateTime.now());

        rocketRepository.saveAll(events);
        rocketProjectionRepository.save(projection);
    }


    private Map<String, Object> parsePayload(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse payload", e);
        }
    }


    private RocketProjection createEmptyProjection(UUID channel) {
        RocketProjection projection = new RocketProjection();
        projection.setChannel(channel);
        projection.setSpeed(0L);
        projection.setStatus("PENDING");
        projection.setLastProcessedMessage(0L);
        projection.setUpdatedAt(LocalDateTime.now());
        return projection;
    }
}
