package com.techingnotes.ucl_draw_simulator.domain.model.enums;

/**
 * Represents the current status of a Champions League draw
 */
public enum DrawStatus {
    PENDING("Draw not started yet"),
    IN_PROGRESS("Draw is being executed"),
    COMPLETED("Draw finished successfully"),
    FAILED("Draw failed due to constraints");

    private final String description;

    DrawStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isFinished() {
        return this == COMPLETED || this == FAILED;
    }
}