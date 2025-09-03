package com.techingnotes.ucl_draw_simulator.application.service;

import com.techingnotes.ucl_draw_simulator.application.dto.response.TeamResponse;
import com.techingnotes.ucl_draw_simulator.application.dto.response.TeamFixturesResponse;
import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawMatchResponse;
import com.techingnotes.ucl_draw_simulator.application.port.in.TeamQueryUseCase;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Team;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.DrawMatch;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.TeamId;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.Federation;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.Pot;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.MatchVenue;
import com.techingnotes.ucl_draw_simulator.domain.repository.TeamRepository;
import com.techingnotes.ucl_draw_simulator.domain.repository.DrawMatchRepository;
import com.techingnotes.ucl_draw_simulator.domain.repository.DrawRepository;
import com.techingnotes.ucl_draw_simulator.domain.exception.TeamNotFoundException;
import com.techingnotes.ucl_draw_simulator.domain.exception.DrawNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Application service for team-related queries
 */
@Service
@Transactional(readOnly = true)
public class TeamQueryService implements TeamQueryUseCase {

    private final TeamRepository teamRepository;
    private final DrawMatchRepository drawMatchRepository;
    private final DrawRepository drawRepository;
    private final DrawMapper drawMapper;

    public TeamQueryService(
            TeamRepository teamRepository,
            DrawMatchRepository drawMatchRepository,
            DrawRepository drawRepository,
            DrawMapper drawMapper) {
        this.teamRepository = teamRepository;
        this.drawMatchRepository = drawMatchRepository;
        this.drawRepository = drawRepository;
        this.drawMapper = drawMapper;
    }

    @Override
    public List<TeamResponse> getAllTeams() {
        List<Team> teams = teamRepository.findAll();
        return teams.stream()
                .map(drawMapper::toTeamResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TeamResponse> getTeamsByPot(int pot) {
        Pot potEnum = Pot.fromNumber(pot);
        List<Team> teams = teamRepository.findByPot(potEnum);
        return teams.stream()
                .map(drawMapper::toTeamResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TeamResponse> getTeamsByFederation(String federationCode) {
        Federation federation = Federation.of(federationCode);
        List<Team> teams = teamRepository.findByFederation(federation);
        return teams.stream()
                .map(drawMapper::toTeamResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TeamResponse getTeamById(String teamId) {
        TeamId id = TeamId.of(Long.valueOf(teamId));
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new TeamNotFoundException(id));
        return drawMapper.toTeamResponse(team);
    }

    @Override
    public TeamFixturesResponse getTeamFixtures(String teamId, String drawId) {
        TeamId teamIdObj = TeamId.of(Long.valueOf(teamId));
        DrawId drawIdObj = DrawId.of(drawId);

        // Verify team exists
        Team team = teamRepository.findById(teamIdObj)
                .orElseThrow(() -> new TeamNotFoundException(teamIdObj));

        // Verify draw exists
        var draw = drawRepository.findById(drawIdObj)
                .orElseThrow(() -> new DrawNotFoundException(drawIdObj));

        // Get all matches for this team in this draw
        List<DrawMatch> allMatches = drawMatchRepository.findByTeam(teamIdObj, drawIdObj);

        // Convert to DTOs
        List<DrawMatchResponse> allMatchResponses = allMatches.stream()
                .map(match -> createMatchResponseFromTeamPerspective(match, team))
                .collect(Collectors.toList());

        // Separate home and away matches
        List<DrawMatchResponse> homeMatches = allMatchResponses.stream()
                .filter(match -> match.venue().equals(MatchVenue.HOME.name()))
                .collect(Collectors.toList());

        List<DrawMatchResponse> awayMatches = allMatchResponses.stream()
                .filter(match -> match.venue().equals(MatchVenue.AWAY.name()))
                .collect(Collectors.toList());

        // Group matches by opponent pot
        Map<String, List<DrawMatchResponse>> matchesByPot = allMatchResponses.stream()
                .collect(Collectors.groupingBy(
                        match -> "POT_" + match.opponentPot()
                ));

        return new TeamFixturesResponse(
                drawMapper.toTeamResponse(team),
                drawId,
                draw.getSeasonYear(),
                allMatchResponses,
                homeMatches,
                awayMatches,
                matchesByPot
        );
    }

    /**
     * Create match response from a specific team's perspective
     */
    private DrawMatchResponse createMatchResponseFromTeamPerspective(DrawMatch match, Team perspectiveTeam) {
        Team opponent = match.getOpponentFor(perspectiveTeam);
        MatchVenue venue = match.getVenueForTeam(perspectiveTeam);

        // Always show the perspective team first, then opponent
        TeamResponse teamResponse = drawMapper.toTeamResponse(perspectiveTeam);
        TeamResponse opponentResponse = drawMapper.toTeamResponse(opponent);

        return new DrawMatchResponse(
                teamResponse,
                opponentResponse,
                venue.name(),
                opponent.getPot().getNumber()
        );
    }

    @Override
    public List<TeamResponse> searchTeamsByName(String namePattern) {
        List<Team> allTeams = teamRepository.findAll();

        // Simple search - in real app you'd have a proper search method in repository
        List<Team> matchingTeams = allTeams.stream()
                .filter(team -> team.getName().toLowerCase().contains(namePattern.toLowerCase()))
                .toList();

        return matchingTeams.stream()
                .map(drawMapper::toTeamResponse)
                .collect(Collectors.toList());
    }
}
