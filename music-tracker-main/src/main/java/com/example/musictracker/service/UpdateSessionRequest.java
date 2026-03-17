package com.example.musictracker.service;

import java.time.LocalDateTime;

/**
 * Request payload for updating a ListeningSession.
 */
public class UpdateSessionRequest {

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int minutes;
    private String artist;
    private String genre;

    public UpdateSessionRequest() {
        // Jackson requires a no-arg constructor.
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }
}
