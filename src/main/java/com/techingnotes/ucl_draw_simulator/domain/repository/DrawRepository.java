package com.techingnotes.ucl_draw_simulator.domain.repository;

import com.techingnotes.ucl_draw_simulator.domain.model.entity.Draw;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.DrawStatus;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Draw aggregate
 * Manages complete draw persistence
 */
public interface DrawRepository {

    /**
     * Save a draw with all its matches
     */
    Draw save(Draw draw);

    /**
     * Find draw by ID
     */
    Optional<Draw> findById(DrawId drawId);

    /**
     * Find all draws
     */
    List<Draw> findAll();

    /**
     * Find draws by season year
     * Multiple draws might exist for same season (if first one failed)
     */
    List<Draw> findBySeasonYear(String seasonYear);

    /**
     * Find draws by status
     * Useful to find completed draws, failed draws, etc.
     */
    List<Draw> findByStatus(DrawStatus status);

    /**
     * Find the latest completed draw for a season
     * The "official" draw result
     */
    Optional<Draw> findLatestCompletedDrawBySeasonYear(String seasonYear);

    /**
     * Find draws created between dates
     * Useful for historical analysis
     */
    List<Draw> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Check if a completed draw exists for the season
     * Prevent multiple official draws for same season
     */
    boolean existsCompletedDrawBySeasonYear(String seasonYear);

    /**
     * Count draws by status
     * Analytics - how many successful vs failed draws
     */
    long countByStatus(DrawStatus status);

    /**
     * Delete draw by ID
     */
    void deleteById(DrawId drawId);

    /**
     * Delete all draws
     */
    void deleteAll();
}