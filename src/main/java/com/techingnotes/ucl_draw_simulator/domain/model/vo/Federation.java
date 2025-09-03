package com.techingnotes.ucl_draw_simulator.domain.model.vo;

import java.util.Objects;

/**
 * Value Object representing a football federation (country)
 * Examples: "ESP", "ENG", "GER", "ITA"
 */
public record Federation(String code) {

    public Federation {
        Objects.requireNonNull(code, "Federation code cannot be null");
        if (code.trim().isEmpty()) {
            throw new IllegalArgumentException("Federation code cannot be empty");
        }
        if (code.length() != 3) {
            throw new IllegalArgumentException("Federation code must be exactly 3 characters");
        }
    }

    public static Federation of(String code) {
        return new Federation(code.toUpperCase().trim());
    }
}
