package com.comeon.assignment.realitycheck.controller;

import com.comeon.assignment.realitycheck.exception.RealityCheckException;
import com.comeon.assignment.realitycheck.model.CheckStatusResponse;
import com.comeon.assignment.realitycheck.model.PlayerRecord;
import com.comeon.assignment.realitycheck.model.RealityCheckSession;
import com.comeon.assignment.realitycheck.model.RealityCheckSessionResponse;
import com.comeon.assignment.realitycheck.model.RestResponse;
import com.comeon.assignment.realitycheck.service.RealityCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Reality Check", description = "Endpoints for reality check session management")
@RestController
@RequestMapping("/realitycheck")
@Slf4j
@RequiredArgsConstructor
public class RealityCheckController {
    private final RealityCheckService service;

    @Operation(summary = "Get reality check status", description = "Retrieve the current reality check status for a player.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CheckStatusResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid player ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player or active check not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class)))
    })
    @GetMapping("/getStatus/{playerId}")
    public RestResponse<CheckStatusResponse> getStatus(@Parameter(description = "Player ID", required = true) @PathVariable long playerId) {
        try {
            String status = service.getStatus(playerId);
            return new RestResponse<>(new CheckStatusResponse(status));
        } catch (RealityCheckException e) {
            return new RestResponse<>(e.getMessage(), null);
        }
    }

    @Operation(summary = "Get or start a reality check", description = "Return the active reality check for a player, or start a new one if none exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reality check status returned", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player not found or active check not available", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class)))
    })
    @GetMapping("/getOrStartCheck/{playerId}/{intervalMinutes}")
    public RestResponse<CheckStatusResponse> getOrStartCheck(
            @Parameter(description = "Player ID", required = true) @PathVariable long playerId,
            @Parameter(description = "Reality check interval in minutes", required = true) @PathVariable int intervalMinutes) {
        try {
            PlayerRecord player = service.findPlayer(playerId);
            if (player == null) {
                throw new RealityCheckException("PLAYER_NOT_FOUND");
            }

            RealityCheckSession session = service.getOrCreateActiveSession(playerId, player.franchiseId, intervalMinutes);
            return new RestResponse<>(new CheckStatusResponse(session.getStatus()));
        } catch (RealityCheckException e) {
            log.error("getOrStartCheck failed for player {}", playerId, e);
            return new RestResponse<>(e.getMessage(), null);
        }
    }

    @Operation(summary = "Acknowledge a reality check", description = "Mark the player's active reality check as acknowledged and return the updated session details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reality check acknowledged successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid player ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "404", description = "No active reality check found for player", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class)))
    })
    @PostMapping("/acknowledge/{playerId}")
    public RestResponse<RealityCheckSessionResponse> acknowledge(@Parameter(description = "Player ID", required = true) @PathVariable long playerId) {
        try {
            RealityCheckSession session = service.acknowledge(playerId);
            PlayerRecord player = service.findPlayer(playerId);
            return new RestResponse<>(RealityCheckSessionResponse.from(session, player != null ? player.timezone : null));
        } catch (RealityCheckException e) {
            return new RestResponse<>(e.getMessage(), null);
        }
    }
}
