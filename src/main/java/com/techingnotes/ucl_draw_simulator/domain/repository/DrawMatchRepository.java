package com.techingnotes.ucl_draw_simulator.domain.repository;

import com.techingnotes.ucl_draw_simulator.domain.model.entity.DrawMatch;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.TeamId;

import java.util.List;

/**
 * Repository interface for DrawMatch entity
 * Provides detailed match queries
 */
public interface DrawMatchRepository {

    /**
     * Save a single match
     */
    DrawMatch save(DrawMatch match);

    /**
     * Save multiple matches
     */
    List<DrawMatch> saveAll(List<DrawMatch> matches);

    /**
     * Find all matches for a specific draw
     */
    List<DrawMatch> findByDrawId(DrawId drawId);

    /**
     * Find all matches for a specific team
     * Used to display team's fixture list
     */
    List<DrawMatch> findByTeam(TeamId teamId, DrawId drawId);

    /**
     * Find home matches for a team in a specific draw
     */
    List<DrawMatch> findHomeMatchesByTeam(TeamId teamId, DrawId drawId);

    /**
     * Find away matches for a team in a specific draw
     */
    List<DrawMatch> findAwayMatchesByTeam(TeamId teamId, DrawId drawId);

    /**
     * Find matches between teams from specific pots
     * Analytics - which pot combinations are most common
     */
    List<DrawMatch> findByHomeTeamPotAndAwayTeamPot(Pot homeTeamPot, Pot awayTeamPot, DrawId drawId);

    /**
     * Find matches involving teams from a specific federation
     * Check federation distribution in the draw
     */
    List<DrawMatch> findByTeamsFederation(String federationCode, DrawId drawId);

    /**
     * Count matches for a specific team in a draw
     * Validation - should always be 8
     */
    long countByTeam(TeamId teamId, DrawId drawId);

    /**
     * Count home matches for a team in a draw
     * Validation - should always be 4
     */
    long countHomeMatchesByTeam(TeamId teamId, DrawId drawId);

    /**
     * Delete all matches for a specific draw
     */
    void deleteByDrawId(DrawId drawId);
}