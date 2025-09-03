package com.techingnotes.ucl_draw_simulator.domain.exception;

import com.techingnotes.ucl_draw_simulator.domain.model.vo.TeamId;

/**
 * Domain exception thrown when a team is not found
 */
public class TeamNotFoundException extends RuntimeException {

    private final TeamId teamId;

    public TeamNotFoundException(TeamId teamId) {
        super("Team not found with ID: " + teamId.value());
        this.teamId = teamId;
    }

    public TeamNotFoundException(String teamName) {
        super("Team not found with name: " + teamName);
        this.teamId = null;
    }

    public TeamId getTeamId() {
        return teamId;
    }
}
