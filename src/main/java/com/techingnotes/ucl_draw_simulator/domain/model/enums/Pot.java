package com.techingnotes.ucl_draw_simulator.domain.model.enums;

/**
 * Represents the 4 pots in Champions League draw
 * Each pot contains 9 teams based on UEFA coefficient
 */
public enum Pot {
    POT_1(1, "Highest coefficient teams"),
    POT_2(2, "Second tier teams"),
    POT_3(3, "Third tier teams"),
    POT_4(4, "Lowest coefficient teams");

    private final int number;
    private final String description;

    Pot(int number, String description) {
        this.number = number;
        this.description = description;
    }

    public int getNumber() {
        return number;
    }

    public String getDescription() {
        return description;
    }

    public static Pot fromNumber(int number) {
        return switch (number) {
            case 1 -> POT_1;
            case 2 -> POT_2;
            case 3 -> POT_3;
            case 4 -> POT_4;
            default -> throw new IllegalArgumentException("Invalid pot number: " + number);
        };
    }
}