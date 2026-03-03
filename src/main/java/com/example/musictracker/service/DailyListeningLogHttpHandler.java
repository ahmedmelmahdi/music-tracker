package com.example.musictracker.service;

import com.example.musictracker.business.MusicTrackerBusinessManager;
import com.example.musictracker.model.DailyListeningLog;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * HTTP handler that exposes DailyListeningLog CRUD operations.
 *
 * <p>Supported routes:</p>
 * <ul>
 *   <li>GET /trackers/{trackerId}/logs - list logs for a tracker</li>
 *   <li>POST /logs - create log (JSON body: {"trackerId":1,"logDate":"2026-02-24",...})</li>
 *   <li>GET /logs/{id} - get log by id</li>
 *   <li>PUT /logs/{id} - update log summary (JSON body: {"totalMinutes":...,"topArtist":"...","topGenre":"..."})</li>
 *   <li>DELETE /logs/{id} - delete log</li>
 * </ul>
 */
public class DailyListeningLogHttpHandler implements HttpHandler {

    private final MusicTrackerBusinessManager business;

    public DailyListeningLogHttpHandler(MusicTrackerBusinessManager business) {
        this.business = business;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            // /trackers/{trackerId}/logs
            Long trackerId = PathParams.tryParseNestedId(path, "/trackers/", "/logs");
            if (trackerId != null) {
                if (!"GET".equalsIgnoreCase(method)) {
                    HttpUtil.writeText(exchange, 405, "Method Not Allowed");
                    return;
                }
                List<DailyListeningLog> logs = business.getDailyLogsByTracker(trackerId);
                HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(logs));
                return;
            }

            // /logs (collection: list all logs OR create)
            if (path.equals("/logs") || path.equals("/logs/")) {
                if ("GET".equalsIgnoreCase(method)) {
                    List<DailyListeningLog> logs = business.getAllDailyLogs();
                    HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(logs));
                    return;
                }
                if (!"POST".equalsIgnoreCase(method)) {
                    HttpUtil.writeText(exchange, 405, "Method Not Allowed");
                    return;
                }
                String body = HttpUtil.readRequestBody(exchange);
                CreateDailyLogRequest req = JsonUtil.MAPPER.readValue(body, CreateDailyLogRequest.class);

                if (req.getTrackerId() <= 0) {
                    throw new IllegalArgumentException("trackerId must be > 0");
                }
                if (req.getLogDate() == null) {
                    throw new IllegalArgumentException("logDate is required (YYYY-MM-DD)");
                }

                DailyListeningLog created = business.createDailyLog(
                        req.getTrackerId(),
                        req.getLogDate(),
                        req.getTotalMinutes(),
                        req.getTopArtist(),
                        req.getTopGenre()
                );
                HttpUtil.writeJson(exchange, 201, JsonUtil.MAPPER.writeValueAsString(created));
                return;
            }

            // /logs/{id}
            Long logId = PathParams.tryParseId(path, "/logs/");
            if (logId != null) {
                handleItem(exchange, method, logId);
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

    private void handleItem(HttpExchange exchange, String method, long dailyLogId) throws Exception {
        if ("GET".equalsIgnoreCase(method)) {
            DailyListeningLog log = business.getDailyLogById(dailyLogId);
            if (log == null) {
                HttpUtil.writeText(exchange, 404, "Daily log not found");
                return;
            }
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(log));
            return;
        }

        if ("PUT".equalsIgnoreCase(method)) {
            String body = HttpUtil.readRequestBody(exchange);
            UpdateDailyLogRequest req = JsonUtil.MAPPER.readValue(body, UpdateDailyLogRequest.class);

            boolean ok = business.updateDailyLog(dailyLogId, req.getTotalMinutes(), req.getTopArtist(), req.getTopGenre());
            if (!ok) {
                HttpUtil.writeText(exchange, 404, "Daily log not found");
                return;
            }
            DailyListeningLog updated = business.getDailyLogById(dailyLogId);
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(updated));
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            boolean ok = business.deleteDailyLog(dailyLogId);
            if (!ok) {
                HttpUtil.writeText(exchange, 404, "Daily log not found");
                return;
            }
            HttpUtil.writeText(exchange, 204, "");
            return;
        }

        HttpUtil.writeText(exchange, 405, "Method Not Allowed");
    }
}
