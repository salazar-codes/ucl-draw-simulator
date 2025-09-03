package com.techingnotes.ucl_draw_simulator.application.dto.response;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for a team's complete fixture list
 */
public record TeamFixturesResponse(
        TeamResponse team,
        String drawId,
        String seasonYear,
        List<DrawMatchResponse> allMatches,
        List<DrawMatchResponse> homeMatches,
        List<DrawMatchResponse> awayMatches,
        Map<String, List<DrawMatchResponse>> matchesByPot // "POT_1" -> [matches]
) {}