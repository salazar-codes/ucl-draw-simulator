package com.techingnotes.ucl_draw_simulator.domain.model.entity;

import com.techingnotes.ucl_draw_simulator.domain.model.enums.DrawStatus;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.MatchVenue;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregate Root representing a complete Champions League draw
 * Contains all matches and enforces business rules
 */
public class Draw {

    private final DrawId id;
    private final LocalDateTime createdAt;
    private final String seasonYear; // e.g., "2025-2026"
    private DrawStatus status;
    private LocalDateTime completedAt;
    private final List<DrawMatch> matches;
    private final Set<Team> participatingTeams;

    public Draw(DrawId id, String seasonYear, Set<Team> participatingTeams) {
        this.id = Objects.requireNonNull(id, "Draw ID cannot be null");
        this.seasonYear = validateSeasonYear(seasonYear);
        this.participatingTeams = validateParticipatingTeams(participatingTeams);
        this.createdAt = LocalDateTime.now();
        this.status = DrawStatus.PENDING;
        this.matches = new ArrayList<>();
    }

    private String validateSeasonYear(String seasonYear) {
        Objects.requireNonNull(seasonYear, "Season year cannot be null");
        if (!seasonYear.matches("\\d{4}-\\d{4}")) {
            throw new IllegalArgumentException("Season year must be in format YYYY-YYYY");
        }
        return seasonYear;
    }

    private Set<Team> validateParticipatingTeams(Set<Team> teams) {
        Objects.requireNonNull(teams, "Participating teams cannot be null");
        if (teams.size() != 36) {
            throw new IllegalArgumentException("Champions League must have exactly 36 teams");
        }

        // Validate pot distribution: exactly 9 teams per pot
        Map<Pot, Long> potCounts = teams.stream()
                .collect(Collectors.groupingBy(Team::getPot, Collectors.counting()));

        for (Pot pot : Pot.values()) {
            if (potCounts.getOrDefault(pot, 0L) != 9) {
                throw new IllegalArgumentException("Each pot must have exactly 9 teams. Pot " +
                        pot.getNumber() + " has " + potCounts.getOrDefault(pot, 0L) + " teams");
            }
        }

        return new HashSet<>(teams); // Defensive copy
    }

    /**
     * Add a match to the draw
     * Validates business rules before adding
     */
    public void addMatch(DrawMatch match) {
        Objects.requireNonNull(match, "Match cannot be null");

        if (status != DrawStatus.PENDING && status != DrawStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot add matches to a " + status + " draw");
        }

        if (!match.isValidMatch()) {
            throw new IllegalArgumentException("Invalid match: " + match);
        }

        // Check if teams are part of this draw
        if (!participatingTeams.contains(match.getHomeTeam()) ||
                !participatingTeams.contains(match.getAwayTeam())) {
            throw new IllegalArgumentException("Match contains teams not participating in this draw");
        }

        matches.add(match);

        if (status == DrawStatus.PENDING) {
            status = DrawStatus.IN_PROGRESS;
        }
    }

    /**
     * Mark the draw as completed
     * Validates that all teams have exactly 8 matches
     */
    public void complete() {
        if (status != DrawStatus.IN_PROGRESS) {
            throw new IllegalStateException("Can only complete a draw in progress");
        }

        validateDrawCompleteness();

        this.status = DrawStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * Business rule validation: Each team must have exactly 8 matches
     * with exactly 2 teams from each pot
     */
    private void validateDrawCompleteness() {
        Map<Team, List<DrawMatch>> teamMatches = getMatchesByTeam();

        for (Team team : participatingTeams) {
            List<DrawMatch> teamMatchList = teamMatches.getOrDefault(team, List.of());

            if (teamMatchList.size() != 8) {
                throw new IllegalStateException("Team " + team.getName() +
                        " has " + teamMatchList.size() + " matches, expected 8");
            }

            // Validate pot distribution for this team
            validateTeamPotDistribution(team, teamMatchList);

            // Validate venue distribution (4 home, 4 away)
            validateTeamVenueDistribution(team, teamMatchList);
        }
    }

    private void validateTeamPotDistribution(Team team, List<DrawMatch> teamMatches) {
        Map<Pot, Long> opponentPotCounts = teamMatches.stream()
                .map(match -> match.getOpponentFor(team).getPot())
                .collect(Collectors.groupingBy(pot -> pot, Collectors.counting()));

        for (Pot pot : Pot.values()) {
            if (opponentPotCounts.getOrDefault(pot, 0L) != 2) {
                throw new IllegalStateException("Team " + team.getName() +
                        " must face exactly 2 teams from " + pot + ", but faces " +
                        opponentPotCounts.getOrDefault(pot, 0L));
            }
        }
    }

    private void validateTeamVenueDistribution(Team team, List<DrawMatch> teamMatches) {
        Map<Boolean, Long> venueCounts = teamMatches.stream()
                .collect(Collectors.groupingBy(
                        match -> match.getVenueForTeam(team) == MatchVenue.HOME,
                        Collectors.counting()
                ));

        long homeMatches = venueCounts.getOrDefault(true, 0L);
        long awayMatches = venueCounts.getOrDefault(false, 0L);

        if (homeMatches != 4 || awayMatches != 4) {
            throw new IllegalStateException("Team " + team.getName() +
                    " must have 4 home and 4 away matches, but has " +
                    homeMatches + " home and " + awayMatches + " away");
        }
    }

    /**
     * Get all matches grouped by team
     */
    public Map<Team, List<DrawMatch>> getMatchesByTeam() {
        Map<Team, List<DrawMatch>> teamMatches = new HashMap<>();

        for (DrawMatch match : matches) {
            teamMatches.computeIfAbsent(match.getHomeTeam(), k -> new ArrayList<>()).add(match);
            teamMatches.computeIfAbsent(match.getAwayTeam(), k -> new ArrayList<>()).add(match);
        }

        return teamMatches;
    }

    public void markAsFailed() {
        this.status = DrawStatus.FAILED;
        this.completedAt = LocalDateTime.now();
    }

    // Getters
    public DrawId getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getSeasonYear() { return seasonYear; }
    public DrawStatus getStatus() { return status; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public List<DrawMatch> getMatches() { return new ArrayList<>(matches); } // Defensive copy
    public Set<Team> getParticipatingTeams() { return new HashSet<>(participatingTeams); } // Defensive copy
    public int getTotalMatches() { return matches.size(); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Draw draw = (Draw) obj;
        return Objects.equals(id, draw.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Draw{" +
                "id=" + id +
                ", seasonYear='" + seasonYear + '\'' +
                ", status=" + status +
                ", totalMatches=" + matches.size() +
                ", teams=" + participatingTeams.size() +
                '}';
    }
}