package com.techingnotes.ucl_draw_simulator.application.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Draw information
 */
public record DrawResponse(
        String id,
        String seasonYear,
        String status,
        LocalDateTime createdAt,
        LocalDateTime completedAt,
        int totalMatches,
        int totalTeams,
        List<DrawMatchResponse> matches
) {}
