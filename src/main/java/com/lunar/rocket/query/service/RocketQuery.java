package com.lunar.rocket.query.service;

import com.lunar.rocket.common.model.external.RocketStatus;
import com.lunar.rocket.query.persistence.RocketProjectionRepository;
import com.lunar.rocket.query.persistence.entity.RocketProjection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RocketQuery {

    private final RocketProjectionRepository repository;

    @Autowired
    public RocketQuery(RocketProjectionRepository repository) {
        this.repository = repository;
    }

    public List<RocketStatus> getAllRockets(String sortingFiled, String dir) {
        Sort sortBy = dir.equalsIgnoreCase("desc")
                ? Sort.by(sortingFiled).descending()
                : Sort.by(sortingFiled).ascending();

        return repository.findAll(sortBy).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public Optional<RocketStatus> getRocket(UUID channel) {
        return repository.findByChannel(channel).map(this::mapToResponse);
    }

    private RocketStatus mapToResponse(RocketProjection p) {
        return new RocketStatus(
                p.getChannel(),
                p.getType(),
                p.getSpeed(),
                p.getMission(),
                p.getStatus(),
                p.getReason(),
                p.getUpdatedAt()
        );
    }
}