package com.example.musictracker.service;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Low-level HTTP helper methods for {@link com.sun.net.httpserver.HttpServer} handlers.
 */
public final class HttpUtil {

    private HttpUtil() {
        // Utility class; prevent instantiation.
    }


    /**
     * Adds permissive CORS headers so that a browser-based client (different origin) can call the API.
     *
     * @param exchange current exchange
     */
    public static void applyCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
    }

    /**
     * Reads the full request body as UTF-8 text.
     *
     * @param exchange current exchange
     * @return request body text (possibly empty)
     * @throws IOException if reading fails
     */
    public static String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Writes a JSON response with the provided status code.
     *
     * @param exchange current exchange
     * @param statusCode HTTP status code
     * @param json UTF-8 JSON payload
     * @throws IOException if writing fails
     */
    public static void writeJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        applyCors(exchange);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    /**
     * Writes a plain-text response with the provided status code.
     *
     * @param exchange current exchange
     * @param statusCode HTTP status code
     * @param text UTF-8 payload
     * @throws IOException if writing fails
     */
    public static void writeText(HttpExchange exchange, int statusCode, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        applyCors(exchange);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
