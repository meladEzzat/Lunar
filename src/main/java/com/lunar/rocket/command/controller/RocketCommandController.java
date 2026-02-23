package com.lunar.rocket.command.controller;

import com.lunar.rocket.common.model.RocketMessage;
import com.lunar.rocket.command.service.RocketCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping
public class RocketCommandController {
    private final RocketCommand rocketCommand;

    public RocketCommandController(RocketCommand rocketCommand) {
        this.rocketCommand = rocketCommand;
    }

    @Operation(summary = "Ingest rocket messages", description = "Endpoint used by the test program to push rocket events.")
    @ApiResponse(responseCode = "202", description = "Message accepted and queued for processing")
    @PostMapping("/messages")
    public ResponseEntity<Void> receiveMessage(@RequestBody RocketMessage message) {
        System.out.println(message);
        rocketCommand.processMessage(message);
        return ResponseEntity.accepted().build();
    }
}
