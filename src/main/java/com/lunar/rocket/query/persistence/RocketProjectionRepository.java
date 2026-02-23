package com.lunar.rocket.query.persistence;

import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RocketProjectionRepository extends JpaRepository<RocketProjection, String> {
    Optional<RocketProjection> findByChannel(UUID channel);
}
