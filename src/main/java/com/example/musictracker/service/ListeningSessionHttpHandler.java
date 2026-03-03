package com.example.musictracker.service;

import com.example.musictracker.business.MusicTrackerBusinessManager;
import com.example.musictracker.model.ListeningSession;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * HTTP handler that exposes ListeningSession CRUD operations.
 *
 * <p>Supported routes:</p>
 * <ul>
 *   <li>GET /logs/{dailyLogId}/sessions - list sessions for a daily log</li>
 *   <li>POST /sessions - create session (JSON body: {"dailyLogId":1,"startTime":"2026-02-24T10:00:00",...})</li>
 *   <li>GET /sessions/{id} - get session by id</li>
 *   <li>PUT /sessions/{id} - update session</li>
 *   <li>DELETE /sessions/{id} - delete session</li>
 * </ul>
 */
public class ListeningSessionHttpHandler implements HttpHandler {

    private final MusicTrackerBusinessManager business;

    public ListeningSessionHttpHandler(MusicTrackerBusinessManager business) {
        this.business = business;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            // /logs/{dailyLogId}/sessions
            Long dailyLogId = PathParams.tryParseNestedId(path, "/logs/", "/sessions");
            if (dailyLogId != null) {
                if (!"GET".equalsIgnoreCase(method)) {
                    HttpUtil.writeText(exchange, 405, "Method Not Allowed");
                    return;
                }
                List<ListeningSession> sessions = business.getListeningSessionsByDailyLog(dailyLogId);
                HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(sessions));
                return;
            }

            // /sessions (collection: list all sessions OR create)
            if (path.equals("/sessions") || path.equals("/sessions/")) {
                if ("GET".equalsIgnoreCase(method)) {
                    List<ListeningSession> sessions = business.getAllListeningSessions();
                    HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(sessions));
                    return;
                }
                if (!"POST".equalsIgnoreCase(method)) {
                    HttpUtil.writeText(exchange, 405, "Method Not Allowed");
                    return;
                }
                String body = HttpUtil.readRequestBody(exchange);
                CreateSessionRequest req = JsonUtil.MAPPER.readValue(body, CreateSessionRequest.class);

                if (req.getDailyLogId() <= 0) {
                    throw new IllegalArgumentException("dailyLogId must be > 0");
                }
                if (req.getStartTime() == null) {
                    throw new IllegalArgumentException("startTime is required (YYYY-MM-DDTHH:MM:SS)");
                }
                if (req.getEndTime() == null) {
                    throw new IllegalArgumentException("endTime is required (YYYY-MM-DDTHH:MM:SS)");
                }

                ListeningSession created = business.createListeningSession(
                        req.getDailyLogId(),
                        req.getStartTime(),
                        req.getEndTime(),
                        req.getMinutes(),
                        req.getArtist(),
                        req.getGenre()
                );
                HttpUtil.writeJson(exchange, 201, JsonUtil.MAPPER.writeValueAsString(created));
                return;
            }

            // /sessions/{id}
            Long sessionId = PathParams.tryParseId(path, "/sessions/");
            if (sessionId != null) {
                handleItem(exchange, method, sessionId);
                return;
            }

            HttpUtil.writeText(exchange, 404, "Not Found");
        } catch (SQLException e) {
            HttpUtil.writeText(exchange, 500, "Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            HttpUtil.writeText(exchange, 400, "Bad request: " + e.getMessage());
        } catch (Exception e) {
            HttpUtil.writeText(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleItem(HttpExchange exchange, String method, long sessionId) throws Exception {
        if ("GET".equalsIgnoreCase(method)) {
            ListeningSession session = business.getListeningSessionById(sessionId);
            if (session == null) {
                HttpUtil.writeText(exchange, 404, "Session not found");
                return;
            }
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(session));
            return;
        }

        if ("PUT".equalsIgnoreCase(method)) {
            String body = HttpUtil.readRequestBody(exchange);
            UpdateSessionRequest req = JsonUtil.MAPPER.readValue(body, UpdateSessionRequest.class);

            boolean ok = business.updateListeningSession(
                    sessionId,
                    req.getStartTime(),
                    req.getEndTime(),
                    req.getMinutes(),
                    req.getArtist(),
                    req.getGenre()
            );
            if (!ok) {
                HttpUtil.writeText(exchange, 404, "Session not found");
                return;
            }
            ListeningSession updated = business.getListeningSessionById(sessionId);
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(updated));
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            boolean ok = business.deleteListeningSession(sessionId);
            if (!ok) {
                HttpUtil.writeText(exchange, 404, "Session not found");
                return;
            }
            HttpUtil.writeText(exchange, 204, "");
            return;
        }

        HttpUtil.writeText(exchange, 405, "Method Not Allowed");
    }
}
