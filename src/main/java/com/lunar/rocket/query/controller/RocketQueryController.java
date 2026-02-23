package com.lunar.rocket.query.controller;

import com.lunar.rocket.common.model.external.RocketStatus;
import com.lunar.rocket.query.persistence.entity.RocketProjection;
import com.lunar.rocket.query.service.RocketQuery;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
public class RocketQueryController {

    List<String> allowedSortFields = List.of(
            "channel", "type", "speed", "mission", "status", "updatedAt", "lastProcessedMessage"
    );

    private final RocketQuery rocketService;

    public RocketQueryController(RocketQuery rocketService) {
        this.rocketService = rocketService;
    }

    @Operation(summary = "Get all rocket states", description = "Returns a sorted list of all rockets in the system.")
    @GetMapping("/rockets")
    public List<RocketStatus> listRockets(
            @RequestParam(defaultValue = "channel") String sort,
            @RequestParam(defaultValue = "desc") String dir) {

        if (allowedSortFields.contains(sort)) {
            return rocketService.getAllRockets(sort, dir);
        }

        return rocketService.getAllRockets("updatedAt", dir);
    }

    @Operation(summary = "Get specific rocket states", description = "Returns a specific rocket status using channel id.")
    @GetMapping("/rockets/{channel}")
    public ResponseEntity<RocketStatus> getRocket(@PathVariable String channel) {
        return rocketService.getRocket(UUID.fromString(channel))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
