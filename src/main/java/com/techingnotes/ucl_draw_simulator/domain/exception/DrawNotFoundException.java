package com.techingnotes.ucl_draw_simulator.domain.exception;

import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;

/**
 * Domain exception thrown when a draw is not found
 */
public class DrawNotFoundException extends RuntimeException {

    private final DrawId drawId;

    public DrawNotFoundException(DrawId drawId) {
        super("Draw not found with ID: " + drawId.value());
        this.drawId = drawId;
    }

    public DrawNotFoundException(String seasonYear) {
        super("No draw found for season: " + seasonYear);
        this.drawId = null;
    }

    public DrawId getDrawId() {
        return drawId;
    }
}
