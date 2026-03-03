package com.example.musictracker.service;

/**
 * Request payload for updating a ListeningTracker's name.
 */
public class UpdateTrackerRequest {

    private String name;

    public UpdateTrackerRequest() {
        // Jackson requires a no-arg constructor.
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
