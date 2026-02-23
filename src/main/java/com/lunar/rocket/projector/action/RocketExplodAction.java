package com.lunar.rocket.projector.action;

import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RocketExplodAction implements RocketAction {
    @Override
    public String eventType() {
        return "RocketExploded";
    }

    @Override
    public void execute(RocketProjection rocketProjection, Map<String, Object> payload) {
        rocketProjection.setStatus("EXPLODED");
        rocketProjection.setReason((String) payload.get("reason"));
    }
}
