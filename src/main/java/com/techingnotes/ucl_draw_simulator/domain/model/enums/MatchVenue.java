package com.techingnotes.ucl_draw_simulator.domain.model.enums;

/**
 * Represents where a team plays a specific match
 */
public enum MatchVenue {
    HOME("Home match"),
    AWAY("Away match");

    private final String description;

    MatchVenue(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public MatchVenue opposite() {
        return this == HOME ? AWAY : HOME;
    }
}
