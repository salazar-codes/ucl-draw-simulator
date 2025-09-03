package com.techingnotes.ucl_draw_simulator.application.service;

import com.techingnotes.ucl_draw_simulator.application.dto.request.CreateDrawRequest;
import com.techingnotes.ucl_draw_simulator.application.dto.request.ExecuteDrawRequest;
import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawResponse;
import com.techingnotes.ucl_draw_simulator.application.dto.response.DrawExecutionProgress;
import com.techingnotes.ucl_draw_simulator.application.port.in.DrawManagementUseCase;
import com.techingnotes.ucl_draw_simulator.application.port.out.DrawProgressNotificationPort;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Draw;
import com.techingnotes.ucl_draw_simulator.domain.model.entity.Team;
import com.techingnotes.ucl_draw_simulator.domain.model.vo.DrawId;
import com.techingnotes.ucl_draw_simulator.domain.repository.DrawRepository;
import com.techingnotes.ucl_draw_simulator.domain.repository.TeamRepository;
import com.techingnotes.ucl_draw_simulator.domain.exception.DrawNotFoundException;
import com.techingnotes.ucl_draw_simulator.domain.exception.InvalidDrawException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Application service implementing draw management use cases
 * Orchestrates domain objects and coordinates with external systems
 */
@Service
@Transactional
public class DrawManagementService implements DrawManagementUseCase {

    private final DrawRepository drawRepository;
    private final TeamRepository teamRepository;
    private final DrawExecutionService drawExecutionService;
    private final DrawProgressNotificationPort notificationPort;
    private final DrawMapper drawMapper;

    // Store current draw execution progress
    private final ConcurrentHashMap<String, DrawExecutionProgress> drawProgressMap = new ConcurrentHashMap<>();

    public DrawManagementService(
            DrawRepository drawRepository,
            TeamRepository teamRepository,
            DrawExecutionService drawExecutionService,
            DrawProgressNotificationPort notificationPort,
            DrawMapper drawMapper) {
        this.drawRepository = drawRepository;
        this.teamRepository = teamRepository;
        this.drawExecutionService = drawExecutionService;
        this.notificationPort = notificationPort;
        this.drawMapper = drawMapper;
    }

    @Override
    public DrawResponse createDraw(CreateDrawRequest request) {
        // Check if a completed draw already exists for this season
        if (drawRepository.existsCompletedDrawBySeasonYear(request.seasonYear())) {
            throw new InvalidDrawException("A completed draw already exists for season: " + request.seasonYear());
        }

        // Get all teams for current season (in real app, this would filter by season)
        List<Team> allTeams = teamRepository.findAll();
        if (allTeams.size() != 36) {
            throw new InvalidDrawException("Exactly 36 teams required for Champions League draw, found: " + allTeams.size());
        }

        Set<Team> participatingTeams = Set.copyOf(allTeams);

        // Create new draw
        DrawId drawId = DrawId.generate();
        Draw draw = new Draw(drawId, request.seasonYear(), participatingTeams);

        // Save draw
        Draw savedDraw = drawRepository.save(draw);

        return drawMapper.toResponse(savedDraw);
    }

    @Override
    public DrawResponse executeDraw(ExecuteDrawRequest request) {
        DrawId drawId = DrawId.of(request.drawId());
        Draw draw = drawRepository.findById(drawId)
                .orElseThrow(() -> new DrawNotFoundException(drawId));

        try {
            // Initialize progress tracking
            initializeProgressTracking(request.drawId(), draw.getSeasonYear());

            if (request.enableRealTimeUpdates()) {
                notificationPort.notifyDrawStarted(request.drawId(), draw.getSeasonYear());
            }

            // Execute the draw using domain service
            Draw executedDraw = drawExecutionService.executeDraw(draw, progress -> {
                // Update progress and notify if real-time updates enabled
                drawProgressMap.put(request.drawId(), progress);
                if (request.enableRealTimeUpdates()) {
                    notificationPort.broadcastProgress(progress);
                }
            });

            // Save completed draw
            Draw savedDraw = drawRepository.save(executedDraw);

            if (request.enableRealTimeUpdates()) {
                notificationPort.notifyDrawCompleted(request.drawId(), draw.getSeasonYear());
            }

            // Clean up progress tracking
            drawProgressMap.remove(request.drawId());

            return drawMapper.toResponse(savedDraw);

        } catch (Exception e) {
            draw.markAsFailed();
            drawRepository.save(draw);

            if (request.enableRealTimeUpdates()) {
                notificationPort.notifyDrawFailed(request.drawId(), draw.getSeasonYear(), e.getMessage());
            }

            drawProgressMap.remove(request.drawId());
            throw new InvalidDrawException("Draw execution failed: " + e.getMessage(), e);
        }
    }

    private void initializeProgressTracking(String drawId, String seasonYear) {
        DrawExecutionProgress initialProgress = new DrawExecutionProgress(
                drawId,
                "STARTING",
                0,
                36,
                "",
                "",
                0.0,
                "Initializing draw for season " + seasonYear
        );
        drawProgressMap.put(drawId, initialProgress);
    }

    @Override
    @Transactional(readOnly = true)
    public DrawExecutionProgress getDrawProgress(String drawId) {
        return drawProgressMap.get(drawId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrawResponse> getAllDraws() {
        List<Draw> draws = drawRepository.findAll();
        return draws.stream()
                .map(drawMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrawResponse> getDrawsBySeasonYear(String seasonYear) {
        List<Draw> draws = drawRepository.findBySeasonYear(seasonYear);
        return draws.stream()
                .map(drawMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DrawResponse getLatestCompletedDraw(String seasonYear) {
        Draw draw = drawRepository.findLatestCompletedDrawBySeasonYear(seasonYear)
                .orElseThrow(() -> new DrawNotFoundException(seasonYear));
        return drawMapper.toResponse(draw);
    }

    @Override
    @Transactional(readOnly = true)
    public DrawResponse getDrawById(String drawId) {
        DrawId id = DrawId.of(drawId);
        Draw draw = drawRepository.findById(id)
                .orElseThrow(() -> new DrawNotFoundException(id));
        return drawMapper.toResponse(draw);
    }

    @Override
    public void deleteDraw(String drawId) {
        DrawId id = DrawId.of(drawId);
        Draw draw = drawRepository.findById(id)
                .orElseThrow(() -> new DrawNotFoundException(id));

        if (draw.getStatus().isFinished()) {
            throw new InvalidDrawException("Cannot delete a completed or failed draw");
        }

        drawRepository.deleteById(id);
        drawProgressMap.remove(drawId);
    }
}
