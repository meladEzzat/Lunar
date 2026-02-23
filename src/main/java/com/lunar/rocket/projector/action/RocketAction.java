package com.lunar.rocket.projector.action;

import com.lunar.rocket.query.persistence.entity.RocketProjection;

import java.util.Map;

public interface RocketAction {
    String eventType();
    void execute(RocketProjection rocketProjection, Map<String, Object> payload);
}
