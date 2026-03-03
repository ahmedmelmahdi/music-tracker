package com.example.musictracker.model;

import java.time.LocalDateTime;

public class ListeningSession {
    private long sessionId;
    private long dailyLogId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int minutes;
    private String artist;
    private String genre;

    public ListeningSession() { }

    public ListeningSession(long sessionId, long dailyLogId, LocalDateTime startTime,
                            LocalDateTime endTime, int minutes, String artist, String genre) {
        this.sessionId = sessionId;
        this.dailyLogId = dailyLogId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.minutes = minutes;
        this.artist = artist;
        this.genre = genre;
    }

    public long getSessionId() { return sessionId; }
    public void setSessionId(long sessionId) { this.sessionId = sessionId; }

    public long getDailyLogId() { return dailyLogId; }
    public void setDailyLogId(long dailyLogId) { this.dailyLogId = dailyLogId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public int getMinutes() { return minutes; }
    public void setMinutes(int minutes) { this.minutes = minutes; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    @Override
    public String toString() {
        return "ListeningSession{" +
                "sessionId=" + sessionId +
                ", dailyLogId=" + dailyLogId +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", minutes=" + minutes +
                ", artist='" + artist + '\'' +
                ", genre='" + genre + '\'' +
                '}';
    }
}
