package com.lunar.rocket.query.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "rocket_projection")
public class RocketProjection {

    @Id
    private UUID channel;
    private String type;
    private String mission;
    private long speed;
    private String status;
    private long lastProcessedMessage;
    private LocalDateTime updatedAt;
    private String reason;

    @Version
    private Integer version;
}
