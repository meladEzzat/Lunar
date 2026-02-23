package com.lunar.rocket.projector.action;

import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RocketSpeedIncreasedAction implements RocketAction {
    @Override
    public String eventType() {
        return "RocketSpeedIncreased";
    }

    @Override
    public void execute(RocketProjection rocketProjection, Map<String, Object> payload) {
        long delta = ((Number) payload.get("by")).longValue();
        rocketProjection.setSpeed(rocketProjection.getSpeed() + delta);
    }
}
