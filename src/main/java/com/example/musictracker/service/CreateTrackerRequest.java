package com.example.musictracker.service;

/**
 * Request payload for creating a ListeningTracker.
 */
public class CreateTrackerRequest {

    private String name;

    public CreateTrackerRequest() {
        // Jackson requires a no-arg constructor.
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
