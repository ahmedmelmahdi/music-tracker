package com.example.musictracker.model;

import java.time.LocalDateTime;

public class ListeningTracker {
    private long trackerId;
    private String name;
    private LocalDateTime createdAt;

    public ListeningTracker() { }

    public ListeningTracker(long trackerId, String name, LocalDateTime createdAt) {
        this.trackerId = trackerId;
        this.name = name;
        this.createdAt = createdAt;
    }

    public long getTrackerId() { return trackerId; }
    public void setTrackerId(long trackerId) { this.trackerId = trackerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "ListeningTracker{" +
                "trackerId=" + trackerId +
                ", name='" + name + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
