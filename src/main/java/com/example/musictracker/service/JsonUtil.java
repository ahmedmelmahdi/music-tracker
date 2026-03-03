package com.example.musictracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Shared JSON utilities for the service/microservice layer.
 *
 * <p>This project intentionally avoids Spring Boot and instead uses:
 * <ul>
 *   <li>Java built-in {@code com.sun.net.httpserver.HttpServer} for hosting</li>
 *   <li>Jackson for JSON serialization/deserialization</li>
 * </ul>
 * </p>
 */
public final class JsonUtil {

    /**
     * Thread-safe, shared Jackson mapper.
     */
    public static final ObjectMapper MAPPER = buildMapper();

    private JsonUtil() {
        // Utility class; prevent instantiation.
    }

    private static ObjectMapper buildMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
