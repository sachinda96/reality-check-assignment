package com.comeon.assignment.realitycheck.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response wrapper for a reality check session with formatted acknowledgment timestamp.")
public class RealityCheckSessionResponse {
    @Schema(description = "The underlying reality check session.", implementation = RealityCheckSession.class)
    private RealityCheckSession session;

    @Schema(description = "Acknowledgment timestamp formatted in the player's timezone.", example = "6 July 26 14:35")
    private String acknowledgedAtFormatted;

    public static RealityCheckSessionResponse from(RealityCheckSession session, String timezone) {
        String formattedAcknowledgedAt = null;
        if (session != null && session.getAcknowledgedAt() != null && timezone != null) {
            formattedAcknowledgedAt = java.time.format.DateTimeFormatter
                    .ofPattern("d MMMM yy HH:mm")
                    .withZone(java.time.ZoneId.of(timezone))
                    .format(session.getAcknowledgedAt());
        }
        return new RealityCheckSessionResponse(session, formattedAcknowledgedAt);
    }
}
