package com.comeon.assignment.realitycheck.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "A simple response carrying the player's active reality check status.")
public class CheckStatusResponse {
    @Schema(description = "Current reality check status.", example = "ACTIVE")
    private String status;
}
