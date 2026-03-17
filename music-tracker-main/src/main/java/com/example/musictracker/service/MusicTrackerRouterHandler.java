package com.example.musictracker.service;

import com.example.musictracker.business.MusicTrackerBusinessManager;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

/**
 * Simple router that delegates requests to entity-specific handlers.
 *
 * <p>{@link com.sun.net.httpserver.HttpServer} routes by path prefix. This router allows
 * multiple overlapping route patterns (e.g., {@code /trackers/{id}} and {@code /trackers/{id}/logs})
 * without registering conflicting contexts.</p>
 */
public class MusicTrackerRouterHandler implements HttpHandler {

    private final ListeningTrackerHttpHandler trackerHandler;
    private final DailyListeningLogHttpHandler logHandler;
    private final ListeningSessionHttpHandler sessionHandler;

    public MusicTrackerRouterHandler(MusicTrackerBusinessManager business) {
        this.trackerHandler = new ListeningTrackerHttpHandler(business);
        this.logHandler = new DailyListeningLogHttpHandler(business);
        this.sessionHandler = new ListeningSessionHttpHandler(business);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        // CORS preflight support for browser-based clients
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            HttpUtil.applyCors(exchange);
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        // Health check (optional but convenient for screenshots)
        if ("/".equals(path) || "/health".equals(path)) {
            HttpUtil.writeText(exchange, 200, "OK");
            return;
        }

        if (path.startsWith("/trackers")) {
            // trackerHandler also handles /trackers/{id}. logHandler handles /trackers/{id}/logs.
            // Delegate to logHandler first for the nested route.
            if (path.matches("^/trackers/\\d+/logs/?$")) {
                logHandler.handle(exchange);
                return;
            }
            trackerHandler.handle(exchange);
            return;
        }

        if (path.startsWith("/logs")) {
            // sessionHandler handles /logs/{id}/sessions.
            if (path.matches("^/logs/\\d+/sessions/?$")) {
                sessionHandler.handle(exchange);
                return;
            }
            logHandler.handle(exchange);
            return;
        }

        if (path.startsWith("/sessions")) {
            sessionHandler.handle(exchange);
            return;
        }

        HttpUtil.writeText(exchange, 404, "Not Found");
    }
}
