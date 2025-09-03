package com.techingnotes.ucl_draw_simulator.domain.model.entity;

import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.Federation;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.TeamId;

import java.util.Objects;

/**
 * Core domain entity representing a football team
 * Contains all business rules related to team eligibility and constraints
 */
public class Team {

    private final TeamId id;
    private final String name;
    private final Federation federation;
    private final Pot pot;
    private final int coefficientRanking;

    public Team(TeamId id, String name, Federation federation, Pot pot, int coefficientRanking) {
        this.id = Objects.requireNonNull(id, "Team ID cannot be null");
        this.name = validateName(name);
        this.federation = Objects.requireNonNull(federation, "Federation cannot be null");
        this.pot = Objects.requireNonNull(pot, "Pot cannot be null");
        this.coefficientRanking = validateRanking(coefficientRanking);
    }

    private String validateName(String name) {
        Objects.requireNonNull(name, "Team name cannot be null");
        String trimmedName = name.trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be empty");
        }
        return trimmedName;
    }

    private int validateRanking(int ranking) {
        if (ranking < 1 || ranking > 36) {
            throw new IllegalArgumentException("Coefficient ranking must be between 1 and 36");
        }
        return ranking;
    }

    /**
     * Business rule: Teams from the same federation cannot face each other
     */
    public boolean canFaceTeam(Team otherteam) {
        Objects.requireNonNull(otherteam, "Other team cannot be null");
        return !this.federation.equals(otherteam.federation);
    }

    /**
     * Check if two teams are from the same pot
     * Used in draw logic for proper match distribution
     */
    public boolean isFromSamePot(Team otherTeam) {
        Objects.requireNonNull(otherTeam, "Other team cannot be null");
        return this.pot.equals(otherTeam.pot);
    }

    /**
     * Business rule (NEW FORMAT 2024/25): Teams can face opponents from ANY pot
     * Each team faces exactly 2 teams from each of the 4 pots (including their own pot)
     * Total: 8 matches (2×Pot1 + 2×Pot2 + 2×Pot3 + 2×Pot4)
     */
    public boolean canFaceBasedOnPot(Team otherTeam) {
        Objects.requireNonNull(otherTeam, "Other team cannot be null");
        // In the new format, pot doesn't restrict who you can face
        // The only restriction is that you can't face yourself
        return !this.equals(otherTeam);
    }

    // Getters
    public TeamId getId() { return id; }
    public String getName() { return name; }
    public Federation getFederation() { return federation; }
    public Pot getPot() { return pot; }
    public int getCoefficientRanking() { return coefficientRanking; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Team team = (Team) obj;
        return Objects.equals(id, team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Team{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", federation=" + federation +
                ", pot=" + pot +
                ", ranking=" + coefficientRanking +
                '}';
    }
}