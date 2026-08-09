package com.comeon.assignment.realitycheck.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Schema(description = "Standard API response wrapper.")
public class RestResponse implements Serializable {

    @Schema(description = "Payload returned by the endpoint.")
    private Object data;

    @Schema(description = "Error code or message, if the request failed.", example = "NO_ACTIVE_CHECK")
    private String error;

    public RestResponse(Object data) {
        this.data = data;
    }

    public RestResponse(String error, Object data) {
        this.error = error;
        this.data = data;
    }
}
