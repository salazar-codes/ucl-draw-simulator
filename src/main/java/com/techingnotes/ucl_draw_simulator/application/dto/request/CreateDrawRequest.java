package com.techingnotes.ucl_draw_simulator.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for creating a new Champions League draw
 */
public record CreateDrawRequest(
        @NotBlank(message = "Season year is required")
        @Pattern(regexp = "\\d{4}-\\d{4}", message = "Season year must be in format YYYY-YYYY")
        String seasonYear
) {}