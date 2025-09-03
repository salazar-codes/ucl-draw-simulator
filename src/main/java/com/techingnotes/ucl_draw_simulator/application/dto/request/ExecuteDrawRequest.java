package com.techingnotes.ucl_draw_simulator.application.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for executing a Champions League draw
 */
public record ExecuteDrawRequest(
        @NotBlank(message = "Draw ID is required")
        String drawId,

        boolean enableRealTimeUpdates
) {}
