package com.lunar.rocket.projector.action;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ActionRegistry {

    private final Map<String, RocketAction> actionsMap;

    public ActionRegistry(List<RocketAction> actions) {
        this.actionsMap = actions
                .stream()
                .collect(
                        Collectors.toMap(RocketAction::eventType, rocketAction -> rocketAction));
    }

    public RocketAction getRocketAction(String eventType) {
        RocketAction rocketAction = actionsMap.get(eventType);
        if (rocketAction == null) {
            throw new IllegalStateException("No action found for event type " + eventType);
        }
        return rocketAction;
    }
}
