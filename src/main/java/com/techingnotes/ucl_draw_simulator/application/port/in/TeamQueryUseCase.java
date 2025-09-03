package com.techingnotes.ucl_draw_simulator.application.port.in;

import com.techingnotes.ucl_draw_simulator.application.dto.response.TeamFixturesResponse;
import com.techingnotes.ucl_draw_simulator.application.dto.response.TeamResponse;

import java.util.List;

/**
 * Input port for team query operations
 */
public interface TeamQueryUseCase {

    /**
     * Get all teams
     */
    List<TeamResponse> getAllTeams();

    /**
     * Get teams by pot
     */
    List<TeamResponse> getTeamsByPot(int pot);

    /**
     * Get teams by federation
     */
    List<TeamResponse> getTeamsByFederation(String federationCode);

    /**
     * Get team by ID
     */
    TeamResponse getTeamById(String teamId);

    /**
     * Get complete fixture list for a team in a specific draw
     */
    TeamFixturesResponse getTeamFixtures(String teamId, String drawId);

    /**
     * Search teams by name
     */
    List<TeamResponse> searchTeamsByName(String namePattern);
}