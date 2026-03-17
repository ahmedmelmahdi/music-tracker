package com.example.musictracker.service;

/**
 * Tiny helper for parsing simple path parameters for HttpServer routes.
 */
public final class PathParams {

    private PathParams() {
        // Utility class; prevent instantiation.
    }

    /**
     * Attempts to parse a numeric id from a path like "/resource/{id}".
     *
     * @param path full request path
     * @param prefix prefix including trailing slash, e.g. "/trackers/"
     * @return parsed id, or {@code null} if the path does not match the expected format
     */
    public static Long tryParseId(String path, String prefix) {
        if (path == null || prefix == null) {
            return null;
        }
        if (!path.startsWith(prefix)) {
            return null;
        }
        String remainder = path.substring(prefix.length());
        if (remainder.endsWith("/")) {
            remainder = remainder.substring(0, remainder.length() - 1);
        }
        if (remainder.isEmpty()) {
            return null;
        }
        // Only allow digits (avoid accidentally matching nested routes).
        for (int i = 0; i < remainder.length(); i++) {
            if (!Character.isDigit(remainder.charAt(i))) {
                return null;
            }
        }
        return Long.parseLong(remainder);
    }

    /**
     * Attempts to parse a nested path like "/parent/{id}/child".
     *
     * @param path full path
     * @param prefix prefix including trailing slash for the id segment, e.g. "/trackers/"
     * @param suffix suffix including leading slash, e.g. "/logs"
     * @return parsed id, or {@code null} if the path does not match
     */
    public static Long tryParseNestedId(String path, String prefix, String suffix) {
        if (path == null || prefix == null || suffix == null) {
            return null;
        }
        if (!path.startsWith(prefix) || !path.endsWith(suffix)) {
            return null;
        }
        String middle = path.substring(prefix.length(), path.length() - suffix.length());
        if (middle.endsWith("/")) {
            middle = middle.substring(0, middle.length() - 1);
        }
        if (middle.startsWith("/")) {
            middle = middle.substring(1);
        }
        if (middle.isEmpty()) {
            return null;
        }
        for (int i = 0; i < middle.length(); i++) {
            if (!Character.isDigit(middle.charAt(i))) {
                return null;
            }
        }
        return Long.parseLong(middle);
    }
}
