package com.techingnotes.ucl_draw_simulator.application.service;

import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawExecutionProgress;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Draw;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.DrawMatch;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Team;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.MatchVenue;
import com.techingnotes.ucl_draw_simulator.domain.exception.InvalidDrawException;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Domain service that implements the Champions League draw algorithm
 * This is the core business logic for executing draws
 */
@Service
public class DrawExecutionService {

    private final Random random = new Random();

    /**
     * Execute the complete Champions League draw
     *
     * @param draw The draw to execute
     * @param progressCallback Callback for progress updates (can be null)
     * @return The completed draw
     */
    public Draw executeDraw(Draw draw, Consumer<DrawExecutionProgress> progressCallback) {
        if (draw.getStatus().isFinished()) {
            throw new InvalidDrawException("Cannot execute a finished draw");
        }

        Map<Team, Set<Team>> teamOpponents = new HashMap<>();
        Map<Team, Map<Pot, Integer>> teamPotCounts = new HashMap<>();
        Map<Team, Integer> teamHomeMatches = new HashMap<>();

        // Initialize tracking structures
        for (Team team : draw.getParticipatingTeams()) {
            teamOpponents.put(team, new HashSet<>());
            teamPotCounts.put(team, initializePotCounts());
            teamHomeMatches.put(team, 0);
        }

        List<Team> allTeams = new ArrayList<>(draw.getParticipatingTeams());
        Collections.shuffle(allTeams, random); // Randomize draw order

        int totalTeams = allTeams.size();
        int processedTeams = 0;

        // Process each team to assign their 8 opponents
        for (Team currentTeam : allTeams) {
            notifyProgress(progressCallback, draw.getId().value().toString(),
                    "DRAWING_TEAM", processedTeams, totalTeams - processedTeams,
                    currentTeam.getName(), "",
                    (double) processedTeams / totalTeams * 100,
                    "Drawing opponents for " + currentTeam.getName());

            try {
                assignOpponentsForTeam(currentTeam, draw, teamOpponents, teamPotCounts, teamHomeMatches);
                processedTeams++;

            } catch (Exception e) {
                throw new InvalidDrawException("Failed to assign opponents for team " +
                        currentTeam.getName() + ": " + e.getMessage(), e);
            }
        }

        // Create all matches and add to draw
        createAndAddMatches(draw, teamOpponents, teamHomeMatches);

        // Complete the draw
        draw.complete();

        notifyProgress(progressCallback, draw.getId().value().toString(),
                "COMPLETED", totalTeams, 0, "", "",
                100.0, "Draw completed successfully!");

        return draw;
    }

    /**
     * Assign 8 opponents for a specific team following Champions League rules
     */
    private void assignOpponentsForTeam(
            Team team,
            Draw draw,
            Map<Team, Set<Team>> teamOpponents,
            Map<Team, Map<Pot, Integer>> teamPotCounts,
            Map<Team, Integer> teamHomeMatches) {

        Set<Team> assignedOpponents = teamOpponents.get(team);
        Map<Pot, Integer> potCounts = teamPotCounts.get(team);

        // For each pot, assign exactly 2 opponents
        for (Pot pot : Pot.values()) {
            int currentPotCount = potCounts.get(pot);

            while (currentPotCount < 2) {
                Team opponent = selectValidOpponentFromPot(team, pot, draw.getParticipatingTeams(),
                        assignedOpponents, teamOpponents);

                if (opponent == null) {
                    throw new InvalidDrawException("Cannot find valid opponent from " + pot +
                            " for team " + team.getName());
                }

                // Add opponent to current team
                assignedOpponents.add(opponent);
                potCounts.put(pot, currentPotCount + 1);

                // Add current team as opponent to the selected opponent
                teamOpponents.get(opponent).add(team);
                teamPotCounts.get(opponent).put(team.getPot(),
                        teamPotCounts.get(opponent).get(team.getPot()) + 1);

                currentPotCount++;
            }
        }
    }

    /**
     * Select a valid opponent from a specific pot
     */
    private Team selectValidOpponentFromPot(
            Team team,
            Pot pot,
            Set<Team> allTeams,
            Set<Team> alreadyAssignedOpponents,
            Map<Team, Set<Team>> globalOpponents) {

        List<Team> candidateOpponents = allTeams.stream()
                .filter(candidate -> candidate.getPot() == pot)
                .filter(candidate -> !candidate.equals(team)) // Cannot face itself
                .filter(candidate -> !alreadyAssignedOpponents.contains(candidate)) // Not already assigned
                .filter(candidate -> team.canFaceTeam(candidate)) // Federation rules
                .filter(candidate -> globalOpponents.get(candidate).size() < 8) // Opponent not full
                .filter(candidate -> canAssignWithoutViolatingFederationLimit(team, candidate, alreadyAssignedOpponents))
                .collect(Collectors.toList());

        if (candidateOpponents.isEmpty()) {
            return null;
        }

        // Randomly select from valid candidates
        return candidateOpponents.get(random.nextInt(candidateOpponents.size()));
    }

    /**
     * Check if assigning this opponent would violate the max 2 teams per federation rule
     */
    private boolean canAssignWithoutViolatingFederationLimit(Team team, Team candidate, Set<Team> currentOpponents) {
        // Count how many opponents from candidate's federation the team already has
        long samefederationCount = currentOpponents.stream()
                .filter(opponent -> opponent.getFederation().equals(candidate.getFederation()))
                .count();

        // Can assign if less than 2 from same federation
        return samefederationCount < 2;
    }

    /**
     * Create DrawMatch objects and add them to the draw
     */
    private void createAndAddMatches(
            Draw draw,
            Map<Team, Set<Team>> teamOpponents,
            Map<Team, Integer> teamHomeMatches) {

        Set<String> processedPairs = new HashSet<>();

        for (Map.Entry<Team, Set<Team>> entry : teamOpponents.entrySet()) {
            Team team = entry.getKey();
            Set<Team> opponents = entry.getValue();

            for (Team opponent : opponents) {
                // Create unique pair identifier to avoid duplicate matches
                String pairId = createPairId(team, opponent);

                if (processedPairs.contains(pairId)) {
                    continue; // Already processed this pair
                }

                // Determine who plays at home
                Team homeTeam = determineHomeTeam(team, opponent, teamHomeMatches);
                Team awayTeam = homeTeam.equals(team) ? opponent : team;

                // Create match
                DrawMatch match = new DrawMatch(homeTeam, awayTeam);
                draw.addMatch(match);

                // Update home match count
                teamHomeMatches.put(homeTeam, teamHomeMatches.get(homeTeam) + 1);

                processedPairs.add(pairId);
            }
        }
    }

    /**
     * Create unique identifier for team pair (order independent)
     */
    private String createPairId(Team team1, Team team2) {
        Long id1 = team1.getId().value();
        Long id2 = team2.getId().value();

        if (id1.compareTo(id2) < 0) {
            return id1 + "-" + id2;
        } else {
            return id2 + "-" + id1;
        }
    }

    /**
     * Determine which team plays at home
     * Try to balance home matches for both teams
     */
    private Team determineHomeTeam(Team team1, Team team2, Map<Team, Integer> teamHomeMatches) {
        int team1HomeMatches = teamHomeMatches.get(team1);
        int team2HomeMatches = teamHomeMatches.get(team2);

        // If one team has fewer home matches, they play at home
        if (team1HomeMatches < team2HomeMatches) {
            return team1;
        } else if (team2HomeMatches < team1HomeMatches) {
            return team2;
        } else {
            // If equal, choose randomly
            return random.nextBoolean() ? team1 : team2;
        }
    }

    /**
     * Initialize pot counts for a team (0 opponents from each pot initially)
     */
    private Map<Pot, Integer> initializePotCounts() {
        Map<Pot, Integer> potCounts = new HashMap<>();
        for (Pot pot : Pot.values()) {
            potCounts.put(pot, 0);
        }
        return potCounts;
    }

    /**
     * Send progress notification if callback is provided
     */
    private void notifyProgress(Consumer<DrawExecutionProgress> callback, String drawId,
                                String phase, int processed, int remaining, String currentTeam,
                                String lastMatch, double percentage, String message) {
        if (callback != null) {
            DrawExecutionProgress progress = new DrawExecutionProgress(
                    drawId, phase, processed, remaining, currentTeam,
                    lastMatch, percentage, message
            );
            callback.accept(progress);
        }
    }
}
