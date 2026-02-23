package com.lunar.rocket.projector.action;

import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RocketMissionChangeAction implements RocketAction{
    @Override
    public String eventType() {
        return "RocketMissionChanged";
    }

    @Override
    public void execute(RocketProjection rocketProjection, Map<String, Object> payload) {
        rocketProjection.setMission((String) payload.get("newMission"));
    }
}
