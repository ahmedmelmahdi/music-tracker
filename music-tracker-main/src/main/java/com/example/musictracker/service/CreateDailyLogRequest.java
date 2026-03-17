package com.example.musictracker.service;

import java.time.LocalDate;

/**
 * Request payload for creating a DailyListeningLog.
 */
public class CreateDailyLogRequest {

    private long trackerId;
    private LocalDate logDate;
    private int totalMinutes;
    private String topArtist;
    private String topGenre;

    public CreateDailyLogRequest() {
        // Jackson requires a no-arg constructor.
    }

    public long getTrackerId() {
        return trackerId;
    }

    public void setTrackerId(long trackerId) {
        this.trackerId = trackerId;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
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
