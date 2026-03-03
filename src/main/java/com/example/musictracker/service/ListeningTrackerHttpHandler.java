package com.example.musictracker.service;

import com.example.musictracker.business.MusicTrackerBusinessManager;
import com.example.musictracker.model.ListeningTracker;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * HTTP handler that exposes ListeningTracker CRUD operations.
 *
 * <p>Supported routes:</p>
 * <ul>
 *   <li>GET /trackers - list all trackers</li>
 *   <li>POST /trackers - create tracker (JSON body: {"name":"..."})</li>
 *   <li>GET /trackers/{id} - get tracker by id</li>
 *   <li>PUT /trackers/{id} - update tracker name (JSON body: {"name":"..."})</li>
 *   <li>DELETE /trackers/{id} - delete tracker</li>
 * </ul>
 */
public class ListeningTrackerHttpHandler implements HttpHandler {

    private final MusicTrackerBusinessManager business;

    public ListeningTrackerHttpHandler(MusicTrackerBusinessManager business) {
        this.business = business;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (path.equals("/trackers") || path.equals("/trackers/")) {
                handleCollection(exchange, method);
                return;
            }

            // /trackers/{id}
            Long id = PathParams.tryParseId(path, "/trackers/");
            if (id != null) {
                handleItem(exchange, method, id);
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

    private void handleCollection(HttpExchange exchange, String method) throws Exception {
        if ("GET".equalsIgnoreCase(method)) {
            List<ListeningTracker> trackers = business.getAllListeningTrackers();
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(trackers));
            return;
        }

        if ("POST".equalsIgnoreCase(method)) {
            String body = HttpUtil.readRequestBody(exchange);
            CreateTrackerRequest req = JsonUtil.MAPPER.readValue(body, CreateTrackerRequest.class);
            if (req.getName() == null || req.getName().isBlank()) {
                throw new IllegalArgumentException("name is required");
            }
            ListeningTracker created = business.createListeningTracker(req.getName().trim());
            HttpUtil.writeJson(exchange, 201, JsonUtil.MAPPER.writeValueAsString(created));
            return;
        }

        HttpUtil.writeText(exchange, 405, "Method Not Allowed");
    }

    private void handleItem(HttpExchange exchange, String method, long trackerId) throws Exception {
        if ("GET".equalsIgnoreCase(method)) {
            ListeningTracker tracker = business.getListeningTrackerById(trackerId);
            if (tracker == null) {
                HttpUtil.writeText(exchange, 404, "Tracker not found");
                return;
            }
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(tracker));
            return;
        }

        if ("PUT".equalsIgnoreCase(method)) {
            String body = HttpUtil.readRequestBody(exchange);
            UpdateTrackerRequest req = JsonUtil.MAPPER.readValue(body, UpdateTrackerRequest.class);
            if (req.getName() == null || req.getName().isBlank()) {
                throw new IllegalArgumentException("name is required");
            }
            boolean ok = business.updateListeningTrackerName(trackerId, req.getName().trim());
            if (!ok) {
                HttpUtil.writeText(exchange, 404, "Tracker not found");
                return;
            }
            ListeningTracker updated = business.getListeningTrackerById(trackerId);
            HttpUtil.writeJson(exchange, 200, JsonUtil.MAPPER.writeValueAsString(updated));
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            boolean ok = business.deleteListeningTracker(trackerId);
            if (!ok) {
                HttpUtil.writeText(exchange, 404, "Tracker not found");
                return;
            }
            HttpUtil.writeText(exchange, 204, "");
            return;
        }

        HttpUtil.writeText(exchange, 405, "Method Not Allowed");
    }
}
