package com.techingnotes.ucl_draw_simulator.domain.exception;

import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;

/**
 * Domain exception thrown when trying to modify a completed draw
 */
public class DrawAlreadyCompletedException extends RuntimeException {

    private final DrawId drawId;

    public DrawAlreadyCompletedException(DrawId drawId) {
        super("Draw is already completed and cannot be modified: " + drawId.value());
        this.drawId = drawId;
    }

    public DrawId getDrawId() {
        return drawId;
    }
}
