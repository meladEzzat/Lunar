package com.lunar.rocket.common.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Metadata(
        UUID channel,
        long messageNumber,
        OffsetDateTime messageTime,
        MessageType messageType
) {}