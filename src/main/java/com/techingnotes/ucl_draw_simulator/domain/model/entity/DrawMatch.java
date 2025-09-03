package com.techingnotes.ucl_draw_simulator.domain.model.entity;

import com.techingnotes.ucl_draw_simulator.domain.model.enums.MatchVenue;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;

import java.util.Objects;

/**
 * Represents a single match pairing in the draw
 * Each team will have 8 DrawMatch instances (one for each opponent)
 */
public class DrawMatch {

    private final Team homeTeam;
    private final Team awayTeam;
    private final Pot opponentPotFromHomeTeamPerspective;

    public DrawMatch(Team homeTeam, Team awayTeam) {
        this.homeTeam = Objects.requireNonNull(homeTeam, "Home team cannot be null");
        this.awayTeam = Objects.requireNonNull(awayTeam, "Away team cannot be null");

        if (homeTeam.equals(awayTeam)) {
            throw new IllegalArgumentException("A team cannot play against itself");
        }

        this.opponentPotFromHomeTeamPerspective = awayTeam.getPot();
    }

    /**
     * Business rule validation: Check if this match follows Champions League rules
     */
    public boolean isValidMatch() {
        // Teams from same federation cannot face each other
        if (!homeTeam.canFaceTeam(awayTeam)) {
            return false;
        }

        // Teams can face opponents from any pot in the new format
        return homeTeam.canFaceBasedOnPot(awayTeam);
    }

    /**
     * Get the venue for a specific team in this match
     */
    public MatchVenue getVenueForTeam(Team team) {
        Objects.requireNonNull(team, "Team cannot be null");

        if (homeTeam.equals(team)) {
            return MatchVenue.HOME;
        } else if (awayTeam.equals(team)) {
            return MatchVenue.AWAY;
        } else {
            throw new IllegalArgumentException("Team is not part of this match");
        }
    }

    /**
     * Get the opponent for a specific team in this match
     */
    public Team getOpponentFor(Team team) {
        Objects.requireNonNull(team, "Team cannot be null");

        if (homeTeam.equals(team)) {
            return awayTeam;
        } else if (awayTeam.equals(team)) {
            return homeTeam;
        } else {
            throw new IllegalArgumentException("Team is not part of this match");
        }
    }

    // Getters
    public Team getHomeTeam() { return homeTeam; }
    public Team getAwayTeam() { return awayTeam; }
    public Pot getOpponentPotFromHomeTeamPerspective() { return opponentPotFromHomeTeamPerspective; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DrawMatch that = (DrawMatch) obj;
        return Objects.equals(homeTeam, that.homeTeam) &&
                Objects.equals(awayTeam, that.awayTeam);
    }

    @Override
    public int hashCode() {
        return Objects.hash(homeTeam, awayTeam);
    }

    @Override
    public String toString() {
        return homeTeam.getName() + " vs " + awayTeam.getName() +
                " (Home: " + homeTeam.getName() + ")";
    }
}