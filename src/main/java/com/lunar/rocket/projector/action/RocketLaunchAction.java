package com.lunar.rocket.projector.action;

import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RocketLaunchAction implements RocketAction{
    @Override
    public String eventType() {
        return "RocketLaunched";
    }

    @Override
    public void execute(RocketProjection rocketProjection, Map<String, Object> payload) {
        rocketProjection.setType((String) payload.get("type"));
        rocketProjection.setMission((String) payload.get("mission"));
        rocketProjection.setSpeed(((Number) payload.get("launchSpeed")).longValue());
        rocketProjection.setStatus("ACTIVE");
    }
}
