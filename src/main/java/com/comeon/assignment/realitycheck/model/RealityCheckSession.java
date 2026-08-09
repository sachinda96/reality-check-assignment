package com.comeon.assignment.realitycheck.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Data;

@Data
@Schema(description = "A reality check session record for a player.")
public class RealityCheckSession {
    @Schema(description = "Session ID", example = "101")
    private long id;

    @Schema(description = "Player ID", example = "1001")
    private long playerId;

    @Schema(description = "Franchise ID", example = "10")
    private long franchiseId;

    @Schema(description = "Reality check status.", example = "ACTIVE")
    private String status;

    @Schema(description = "Interval in minutes between reality checks.", example = "60")
    private int intervalMinutes;

    @Schema(description = "Epoch seconds when the session started.", example = "1751788800")
    private long startedAt;

    @Schema(description = "Epoch seconds when the last prompt was sent.", example = "1751788800")
    private long lastPromptAt;

    @Schema(description = "Elapsed seconds since the session started.", example = "0")
    private long elapsedSeconds;

    @Schema(description = "Net amount in minor currency units.", example = "-4200")
    private long netAmountMinor;

    @Schema(description = "Whether the player has acknowledged the current reality check.", example = "true")
    private boolean acknowledged;

    @Schema(description = "Raw acknowledgement timestamp in UTC.", example = "2026-08-09T12:35:00Z")
    private Instant acknowledgedAt;

    @Schema(description = "Epoch seconds when the next reality check is due.", example = "4102444800")
    private long nextCheckAt;
}
