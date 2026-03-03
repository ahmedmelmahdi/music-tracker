package com.example.musictracker.model;

import java.time.LocalDate;

public class DailyListeningLog {
    private long dailyLogId;
    private long trackerId;
    private LocalDate logDate;
    private int totalMinutes;
    private String topArtist;
    private String topGenre;

    public DailyListeningLog() { }

    public DailyListeningLog(long dailyLogId, long trackerId, LocalDate logDate,
                             int totalMinutes, String topArtist, String topGenre) {
        this.dailyLogId = dailyLogId;
        this.trackerId = trackerId;
        this.logDate = logDate;
        this.totalMinutes = totalMinutes;
        this.topArtist = topArtist;
        this.topGenre = topGenre;
    }

    public long getDailyLogId() { return dailyLogId; }
    public void setDailyLogId(long dailyLogId) { this.dailyLogId = dailyLogId; }

    public long getTrackerId() { return trackerId; }
    public void setTrackerId(long trackerId) { this.trackerId = trackerId; }

    public LocalDate getLogDate() { return logDate; }
    public void setLogDate(LocalDate logDate) { this.logDate = logDate; }

    public int getTotalMinutes() { return totalMinutes; }
    public void setTotalMinutes(int totalMinutes) { this.totalMinutes = totalMinutes; }

    public String getTopArtist() { return topArtist; }
    public void setTopArtist(String topArtist) { this.topArtist = topArtist; }

    public String getTopGenre() { return topGenre; }
    public void setTopGenre(String topGenre) { this.topGenre = topGenre; }

    @Override
    public String toString() {
        return "DailyListeningLog{" +
                "dailyLogId=" + dailyLogId +
                ", trackerId=" + trackerId +
                ", logDate=" + logDate +
                ", totalMinutes=" + totalMinutes +
                ", topArtist='" + topArtist + '\'' +
                ", topGenre='" + topGenre + '\'' +
                '}';
    }
}
