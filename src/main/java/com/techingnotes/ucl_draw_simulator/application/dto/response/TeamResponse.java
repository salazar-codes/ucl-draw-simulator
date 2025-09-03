package com.techingnotes.ucl_draw_simulator.application.dto.response;

/**
 * Response DTO for Team information
 */
public record TeamResponse(
        String id,
        String name,
        String federation,
        int pot,
        int coefficientRanking
) {}
