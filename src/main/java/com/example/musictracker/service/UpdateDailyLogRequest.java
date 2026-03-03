package com.example.musictracker.service;

/**
 * Request payload for updating a DailyListeningLog.
 */
public class UpdateDailyLogRequest {

    private int totalMinutes;
    private String topArtist;
    private String topGenre;

    public UpdateDailyLogRequest() {
        // Jackson requires a no-arg constructor.
    }

    public int getTotalMinutes() {
        return totalMinutes;
    }

    public void setTotalMinutes(int totalMinutes) {
        this.totalMinutes = totalMinutes;
    }

    public String getTopArtist() {
        return topArtist;
    }

    public void setTopArtist(String topArtist) {
        this.topArtist = topArtist;
    }

    public String getTopGenre() {
        return topGenre;
    }

    public void setTopGenre(String topGenre) {
        this.topGenre = topGenre;
    }
}
