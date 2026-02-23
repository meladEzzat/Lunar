package com.lunar.rocket.common.model.external;

import java.time.LocalDateTime;
import java.util.UUID;

public record RocketStatus(
        UUID channel,
        String type,
        long speed,
        String mission,
        String status,
        String reason,
        LocalDateTime updatedAt
) {}
