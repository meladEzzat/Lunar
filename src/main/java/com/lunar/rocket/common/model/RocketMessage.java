package com.lunar.rocket.common.model;

import java.util.Map;

public record RocketMessage(Metadata metadata, Map<String, Object> message) {}