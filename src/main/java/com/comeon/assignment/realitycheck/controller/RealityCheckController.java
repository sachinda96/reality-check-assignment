package com.comeon.assignment.realitycheck.controller;

import com.comeon.assignment.realitycheck.exception.RealityCheckException;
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
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Tag(name = "Reality Check", description = "Endpoints for reality check session management")
@RestController
@Slf4j
@RequiredArgsConstructor
public class RealityCheckController {
    private final RealityCheckService service;

    @Operation(summary = "Get reality check status", description = "Retrieve the current reality check status for a player.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(type = "string", example = "ACTIVE"))),
            @ApiResponse(responseCode = "400", description = "Invalid player ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player or active check not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class)))
    })
    @GetMapping("/realitycheck/getStatus/{playerId}")
    @ResponseBody
    public String getStatus(@Parameter(description = "Player ID", required = true) @PathVariable long playerId) {
        return service.getStatus(playerId);
    }

    @Operation(summary = "Get or start a reality check", description = "Return the active reality check for a player, or start a new one if none exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reality check status returned", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player not found or active check not available", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class)))
    })
    @GetMapping("/realitycheck/getOrStartCheck/{playerId}/{intervalMinutes}")
    @ResponseBody
    public RestResponse getOrStartCheck(
            @Parameter(description = "Player ID", required = true) @PathVariable long playerId,
            @Parameter(description = "Reality check interval in minutes", required = true) @PathVariable int intervalMinutes) {
        try {
            PlayerRecord p = service.findPlayer(playerId);
            if (p == null) {
                throw new RealityCheckException("PLAYER_NOT_FOUND");
            }
            long franchiseId = p.franchiseId;

            RealityCheckSession s = service.getActiveSession(playerId);

            boolean flag = s == null;
            if (flag) {
                long now = Instant.now().getEpochSecond();
                RealityCheckSession tmp = new RealityCheckSession();
                tmp.setPlayerId(playerId);
                tmp.setFranchiseId(franchiseId);
                tmp.setStatus("ACTIVE");
                tmp.setIntervalMinutes(intervalMinutes);
                tmp.setStartedAt(now);
                tmp.setLastPromptAt(now);
                tmp.setElapsedSeconds(0);
                tmp.setNetAmountMinor(0);
                tmp.setAcknowledged(false);
                tmp.setNextCheckAt(now + (long) intervalMinutes * 60);
                service.insertSession(tmp);

                return new RestResponse(service.getStatus(playerId));
            }

            if (s.getFranchiseId() != franchiseId) {
                throw new RealityCheckException("FRANCHISE_MISMATCH");
            }

            return service.updateSession(playerId, intervalMinutes);
        } catch (RealityCheckException e) {
            log.error("getOrStartCheck failed for player {}", playerId, e);
            return new RestResponse(e.getMessage(), e);
        }
    }

    @Operation(summary = "Acknowledge a reality check", description = "Mark the player's active reality check as acknowledged and return the updated session details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reality check acknowledged successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid player ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "404", description = "No active reality check found for player", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class)))
    })
    @PostMapping("/realitycheck/acknowledge/{playerId}")
    @ResponseBody
    public RestResponse acknowledge(@Parameter(description = "Player ID", required = true) @PathVariable long playerId) {
        try {
            RealityCheckSession s = service.acknowledge(playerId);
            PlayerRecord p = service.findPlayer(playerId);
            String formattedAcknowledgedAt = formatAcknowledgedAt(s.getAcknowledgedAt(), p != null ? p.timezone : null);
            return new RestResponse(new RealityCheckSessionResponse(s, formattedAcknowledgedAt));
        } catch (RealityCheckException e) {
            return new RestResponse(e.getMessage(), e);
        }
    }

    private String formatAcknowledgedAt(Instant acknowledgedAt, String timezone) {
        if (acknowledgedAt == null || timezone == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yy HH:mm");
        return formatter.withZone(ZoneId.of(timezone)).format(acknowledgedAt);
    }
}
