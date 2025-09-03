package com.techingnotes.ucl_draw_simulator.application.port.out;

import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawExecutionProgress;

/**
 * Output port for sending real-time draw progress notifications
 * Will be implemented by WebSocket infrastructure
 */
public interface DrawProgressNotificationPort {

    /**
     * Send progress update to all connected clients
     */
    void broadcastProgress(DrawExecutionProgress progress);

    /**
     * Send progress update to specific client/session
     */
    void sendProgressToSession(String sessionId, DrawExecutionProgress progress);

    /**
     * Notify that draw execution started
     */
    void notifyDrawStarted(String drawId, String seasonYear);

    /**
     * Notify that draw execution completed
     */
    void notifyDrawCompleted(String drawId, String seasonYear);

    /**
     * Notify that draw execution failed
     */
    void notifyDrawFailed(String drawId, String seasonYear, String errorMessage);
}

