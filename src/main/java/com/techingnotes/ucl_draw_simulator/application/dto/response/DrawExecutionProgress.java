package com.techingnotes.ucl_draw_simulator.application.dto.response;

/**
 * DTO for real-time draw execution progress
 */
public record DrawExecutionProgress(
        String drawId,
        String currentPhase, // "STARTING", "DRAWING_POT_1", "COMPLETED", "FAILED"
        int totalTeamsProcessed,
        int totalTeamsRemaining,
        String currentTeamBeingDrawn,
        String lastMatchCreated,
        double progressPercentage,
        String message
) {}
