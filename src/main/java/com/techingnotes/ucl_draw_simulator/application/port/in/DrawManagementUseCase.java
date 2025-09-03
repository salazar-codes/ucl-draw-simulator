package com.techingnotes.ucl_draw_simulator.application.port.in;

import com.techingnotes.ucl_draw_simulator.application.dto.request.CreateDrawRequest;
import com.techingnotes.ucl_draw_simulator.application.dto.request.ExecuteDrawRequest;
import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawExecutionProgress;
import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawResponse;

import java.util.List;

/**
 * Input port for draw management operations
 * Defines the interface for draw-related use cases
 */
public interface DrawManagementUseCase {

    /**
     * Create a new draw for the specified season
     */
    DrawResponse createDraw(CreateDrawRequest request);

    /**
     * Execute the draw algorithm for a pending draw
     */
    DrawResponse executeDraw(ExecuteDrawRequest request);

    /**
     * Get current draw execution progress (for real-time updates)
     */
    DrawExecutionProgress getDrawProgress(String drawId);

    /**
     * Get all draws
     */
    List<DrawResponse> getAllDraws();

    /**
     * Get draws by season year
     */
    List<DrawResponse> getDrawsBySeasonYear(String seasonYear);

    /**
     * Get the latest completed draw for a season
     */
    DrawResponse getLatestCompletedDraw(String seasonYear);

    /**
     * Get draw by ID
     */
    DrawResponse getDrawById(String drawId);

    /**
     * Delete a draw (only if not completed)
     */
    void deleteDraw(String drawId);
}
