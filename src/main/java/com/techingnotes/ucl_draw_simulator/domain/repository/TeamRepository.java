package com.techingnotes.ucl_draw_simulator.domain.repository;

import com.techingnotes.ucl_draw_simulator.domain.model.entity.Team;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.Federation;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.TeamId;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository interface for Team entity
 * Defines what the domain needs for team data access
 */
public interface TeamRepository {

    /**
     * Save a team
     */
    Team save(Team team);

    /**
     * Save multiple teams
     */
    List<Team> saveAll(List<Team> teams);

    /**
     * Find team by ID
     */
    Optional<Team> findById(TeamId teamId);

    /**
     * Find all teams
     */
    List<Team> findAll();

    /**
     * Find teams by pot
     * Essential for draw algorithm - need to get all teams from a specific pot
     */
    List<Team> findByPot(Pot pot);

    /**
     * Find teams by federation
     * Used to check federation conflicts during draw
     */
    List<Team> findByFederation(Federation federation);

    /**
     * Find teams by multiple federations
     * Useful for checking which teams a specific team cannot face
     */
    List<Team> findByFederationIn(Set<Federation> federations);

    /**
     * Count teams by federation
     * Used to validate federation limits (max 2 opponents from same federation)
     */
    long countByFederation(Federation federation);

    /**
     * Find teams for current Champions League season
     * We might have historical data, so this filters current participants
     */
    List<Team> findBySeasonYear(String seasonYear);

    /**
     * Check if team exists by name and federation
     * Useful to prevent duplicates
     */
    boolean existsByNameAndFederation(String name, Federation federation);

    /**
     * Delete team by ID
     */
    void deleteById(TeamId teamId);

    /**
     * Delete all teams
     */
    void deleteAll();
}
