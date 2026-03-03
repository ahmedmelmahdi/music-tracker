package com.example.musictracker.service;

import com.example.musictracker.business.MusicTrackerBusinessManager;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Service host (no Spring Boot).
 *
 * <p><b>How to host/run this service (platform: your local machine, hosted via Java HttpServer):</b></p>
 * <ol>
 *   <li>Ensure your MySQL database is running and your connection settings in {@code com.example.musictracker.db.DbConfig} are correct.</li>
 *   <li>Start the service by running this class:
 *     <ul>
 *       <li>In VS Code: open this file and click <b>Run</b> on {@code main}</li>
 *       <li>Or in terminal (from the project root): {@code mvn -q -DskipTests package} (then run the class from VS Code)</li>
 *     </ul>
 *   </li>
 *   <li>The service listens on: {@code http://localhost:8080}</li>
 * </ol>
 *
 * <p><b>Available endpoints:</b></p>
 * <ul>
 *   <li>Trackers: {@code /trackers} and {@code /trackers/{id}}</li>
 *   <li>Daily Logs: {@code /logs}, {@code /logs/{id}}, {@code /trackers/{trackerId}/logs}</li>
 *   <li>Sessions: {@code /sessions}, {@code /sessions/{id}}, {@code /logs/{dailyLogId}/sessions}</li>
 * </ul>
 */
public class MusicTrackerServiceHost {

    /**
     * Default port for the HTTP service host.
     */
    public static final int PORT = 8080;

    /**
     * Application entry point that starts the hosted services.
     *
     * @param args command-line args (unused)
     * @throws IOException if the HTTP server cannot be started
     */
    public static void main(String[] args) throws IOException {
        MusicTrackerBusinessManager business = new MusicTrackerBusinessManager();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Single router context to avoid overlapping-prefix limitations of HttpServer.
        server.createContext("/", new MusicTrackerRouterHandler(business));

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("MusicTrackerServiceHost started on http://localhost:" + PORT);
        System.out.println("Health check: GET http://localhost:" + PORT + "/health");
        System.out.println("Example:      GET http://localhost:" + PORT + "/trackers");
    }
}
