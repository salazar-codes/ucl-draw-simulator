package com.techingnotes.ucl_draw_simulator.domain.model.vo;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a unique draw identifier
 */
public record DrawId(UUID value) {

    public DrawId {
        Objects.requireNonNull(value, "Draw ID cannot be null");
    }

    public static DrawId generate() {
        return new DrawId(UUID.randomUUID());
    }

    public static DrawId of(UUID value) {
        return new DrawId(value);
    }

    public static DrawId of(String value) {
        return new DrawId(UUID.fromString(value));
    }
}
