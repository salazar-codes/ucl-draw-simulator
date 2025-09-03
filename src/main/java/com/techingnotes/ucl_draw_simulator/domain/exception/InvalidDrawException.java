package com.techingnotes.ucl_draw_simulator.domain.exception;

/**
 * Domain exception thrown when draw business rules are violated
 */
public class InvalidDrawException extends RuntimeException {

    public InvalidDrawException(String message) {
        super(message);
    }

    public InvalidDrawException(String message, Throwable cause) {
        super(message, cause);
    }
}
