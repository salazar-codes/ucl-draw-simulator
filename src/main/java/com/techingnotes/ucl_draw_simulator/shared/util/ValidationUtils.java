package com.techingnotes.ucl_draw_simulator.shared.util;

import java.util.UUID;

/**
 * Utility class for common validation operations
 */
public final class ValidationUtils {

    private ValidationUtils() {
        // Utility class
    }

    /**
     * Validate if string is a valid UUID
     */
    public static boolean isValidUUID(String uuid) {
        if (uuid == null || uuid.trim().isEmpty()) {
            return false;
        }

        try {
            UUID.fromString(uuid);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate season year format (YYYY-YYYY)
     */
    public static boolean isValidSeasonYear(String seasonYear) {
        if (seasonYear == null) {
            return false;
        }

        return seasonYear.matches("\\d{4}-\\d{4}");
    }

    /**
     * Validate pot number (1-4)
     */
    public static boolean isValidPot(int pot) {
        return pot >= 1 && pot <= 4;
    }

    /**
     * Validate federation code (3 letters)
     */
    public static boolean isValidFederationCode(String federationCode) {
        if (federationCode == null) {
            return false;
        }

        return federationCode.matches("^[A-Z]{3}$");
    }
}
