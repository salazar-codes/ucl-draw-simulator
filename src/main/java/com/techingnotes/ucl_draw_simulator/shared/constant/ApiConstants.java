package com.techingnotes.ucl_draw_simulator.shared.constant;

/**
 * API constants for consistent endpoint definitions
 */
public final class ApiConstants {

    private ApiConstants() {
        // Utility class
    }

    public static final String API_VERSION = "/api/v1";

    // Draw Management endpoints
    public static final String DRAWS = API_VERSION + "/draws";
    public static final String DRAW_BY_ID = DRAWS + "/{drawId}";
    public static final String EXECUTE_DRAW = DRAWS + "/{drawId}/execute";
    public static final String DRAW_PROGRESS = DRAWS + "/{drawId}/progress";
    public static final String DRAWS_BY_SEASON = DRAWS + "/season/{seasonYear}";
    public static final String LATEST_COMPLETED_DRAW = DRAWS + "/season/{seasonYear}/latest";

    // Team Query endpoints
    public static final String TEAMS = API_VERSION + "/teams";
    public static final String TEAM_BY_ID = TEAMS + "/{teamId}";
    public static final String TEAMS_BY_POT = TEAMS + "/pot/{pot}";
    public static final String TEAMS_BY_FEDERATION = TEAMS + "/federation/{federationCode}";
    public static final String TEAMS_SEARCH = TEAMS + "/search";
    public static final String TEAM_FIXTURES = TEAMS + "/{teamId}/fixtures/{drawId}";

    // WebSocket endpoints
    public static final String WS_DRAW_PROGRESS = "/ws/draw-progress";
    public static final String WS_TOPIC_PROGRESS = "/topic/draw-progress";
    public static final String WS_TOPIC_DRAW_STARTED = "/topic/draw-started";
    public static final String WS_TOPIC_DRAW_COMPLETED = "/topic/draw-completed";
    public static final String WS_TOPIC_DRAW_FAILED = "/topic/draw-failed";
}
