package com.techingnotes.ucl_draw_simulator.application.dto.response;

/**
 * Response DTO for a single draw match
 */
public record DrawMatchResponse(
        TeamResponse homeTeam,
        TeamResponse awayTeam,
        String venue, // "HOME" or "AWAY" from perspective of first team
        int opponentPot
) {}
