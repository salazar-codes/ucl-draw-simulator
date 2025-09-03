package com.techingnotes.ucl_draw_simulator.application.service;

import com.techingnotes.ucl_draw_simulator.application.dto.response.*;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Draw;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.DrawMatch;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Team;
import com.techingnotes.ucl_draw_simulator.domain.model.enums.MatchVenue;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper between domain objects and DTOs
 * Keeps application layer clean from mapping logic
 */
@Component
public class DrawMapper {

    public DrawResponse toResponse(Draw draw) {
        List<DrawMatchResponse> matchResponses = draw.getMatches().stream()
                .map(this::toMatchResponse)
                .collect(Collectors.toList());

        return new DrawResponse(
                draw.getId().value().toString(),
                draw.getSeasonYear(),
                draw.getStatus().name(),
                draw.getCreatedAt(),
                draw.getCompletedAt(),
                draw.getTotalMatches(),
                draw.getParticipatingTeams().size(),
                matchResponses
        );
    }

    public DrawMatchResponse toMatchResponse(DrawMatch match) {
        return new DrawMatchResponse(
                toTeamResponse(match.getHomeTeam()),
                toTeamResponse(match.getAwayTeam()),
                MatchVenue.HOME.name(), // From home team perspective
                match.getOpponentPotFromHomeTeamPerspective().getNumber()
        );
    }

    public TeamResponse toTeamResponse(Team team) {
        return new TeamResponse(
                team.getId().value().toString(),
                team.getName(),
                team.getFederation().code(),
                team.getPot().getNumber(),
                team.getCoefficientRanking()
        );
    }
}
