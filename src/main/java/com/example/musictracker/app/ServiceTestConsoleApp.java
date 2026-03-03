package com.example.musictracker.app;

import com.example.musictracker.service.JsonUtil;
import com.example.musictracker.service.MusicTrackerServiceHost;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Simple console-based front end that invokes the hosted HTTP services.
 *
 * <p>Assignment alignment:
 * <ul>
 *   <li>This program calls the service layer (HTTP endpoints) to prove functionality.</li>
 *   <li>Run sequence demonstrates: Create → Get → Update → Get → Delete → Get.</li>
 * </ul>
 * </p>
 *
 * <p><b>How to run (in VS Code):</b></p>
 * <ol>
 *   <li>Start the services by running {@code com.example.musictracker.service.MusicTrackerServiceHost}.</li>
 *   <li>Then run this class to execute test calls.</li>
 * </ol>
 */
public class ServiceTestConsoleApp {

    /**
     * Base URL for the locally hosted services.
     */
    private static final String BASE_URL = "http://localhost:" + MusicTrackerServiceHost.PORT;

    /**
     * Application entry point that exercises the service layer.
     *
     * @param args unused
     * @throws Exception if any HTTP request fails
     */
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        System.out.println("=== SERVICE TEST (Trackers CRUD) ===");

        // 1) CREATE a new tracker
        String createBody = "{\"name\":\"My Test Tracker\"}";
        HttpResponse<String> createResp = send(client, "POST", "/trackers", createBody);
        System.out.println("CREATE status=" + createResp.statusCode());
        System.out.println(createResp.body());

        long trackerId = JsonUtil.MAPPER.readTree(createResp.body()).get("trackerId").asLong();
        
        // TEMPORARY PAUSE FOR SQL SCREENSHOT
        System.out.println("\nPAUSE FOR SQL SCREENSHOT");
        System.out.println("Go to MySQL Workbench NOW and run:");
        System.out.println("SELECT * FROM listening_tracker ORDER BY tracker_id DESC;");
        System.out.println("Press ENTER here to continue...");
        new java.util.Scanner(System.in).nextLine();

        // 2) GET the tracker
        HttpResponse<String> get1Resp = send(client, "GET", "/trackers/" + trackerId, null);
        System.out.println("GET (after create) status=" + get1Resp.statusCode());
        System.out.println(get1Resp.body());

        // 3) UPDATE the tracker name
        String updateBody = "{\"name\":\"My Updated Tracker\"}";
        HttpResponse<String> updateResp = send(client, "PUT", "/trackers/" + trackerId, updateBody);
        System.out.println("UPDATE status=" + updateResp.statusCode());
        System.out.println(updateResp.body());

        // 4) GET again after update
        HttpResponse<String> get2Resp = send(client, "GET", "/trackers/" + trackerId, null);
        System.out.println("GET (after update) status=" + get2Resp.statusCode());
        System.out.println(get2Resp.body());

        // 5) DELETE the tracker
        HttpResponse<String> deleteResp = send(client, "DELETE", "/trackers/" + trackerId, null);
        System.out.println("DELETE status=" + deleteResp.statusCode());
        System.out.println(deleteResp.body());

        // 6) GET after delete (should be 404)
        HttpResponse<String> get3Resp = send(client, "GET", "/trackers/" + trackerId, null);
        System.out.println("GET (after delete) status=" + get3Resp.statusCode());
        System.out.println(get3Resp.body());

        System.out.println("\n=== DONE ===");
        System.out.println("Tip for screenshots: capture terminal output + your database table contents after each step.");
    }

    private static HttpResponse<String> send(HttpClient client, String method, String path, String body) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Accept", "application/json");

        if (body != null) {
            b.header("Content-Type", "application/json");
        }

        switch (method.toUpperCase()) {
            case "GET" -> b.GET();
            case "POST" -> b.POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
            case "PUT" -> b.PUT(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
            case "DELETE" -> b.DELETE();
            default -> throw new IllegalArgumentException("Unsupported method: " + method);
        }

        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }
}
