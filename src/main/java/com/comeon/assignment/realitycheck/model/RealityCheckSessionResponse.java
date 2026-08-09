package com.comeon.assignment.realitycheck.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RealityCheckSessionResponse {
    private RealityCheckSession session;
    private String acknowledgedAtFormatted;
}
