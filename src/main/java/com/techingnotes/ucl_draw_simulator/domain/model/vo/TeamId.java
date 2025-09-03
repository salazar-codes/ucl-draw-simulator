package com.techingnotes.ucl_draw_simulator.domain.model.vo;

import java.util.Objects;

/**
 * Value Object representing a unique team identifier
 * Immutable and type-safe alternative to primitive Long
 */
public record TeamId(Long value) {

    public TeamId {
        Objects.requireNonNull(value, "Team ID cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("Team ID must be positive");
        }
    }

    public static TeamId of(Long value) {
        return new TeamId(value);
    }
}
