package com.example.musictracker.dao;

import com.example.musictracker.db.DbUtil;
import com.example.musictracker.model.DailyListeningLog;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyListeningLogDao {

    public DailyListeningLog create(long trackerId, LocalDate logDate, int totalMinutes,
                                   String topArtist, String topGenre) throws SQLException {
        String sql = "INSERT INTO daily_listening_log (tracker_id, log_date, total_minutes, top_artist, top_genre) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, trackerId);
            ps.setDate(2, Date.valueOf(logDate));
            ps.setInt(3, totalMinutes);
            ps.setString(4, topArtist);
            ps.setString(5, topGenre);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return getById(keys.getLong(1));
            }
        }
    }

    public DailyListeningLog getById(long dailyLogId) throws SQLException {
        String sql = "SELECT daily_log_id, tracker_id, log_date, total_minutes, top_artist, top_genre " +
                     "FROM daily_listening_log WHERE daily_log_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, dailyLogId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                DailyListeningLog d = new DailyListeningLog();
                d.setDailyLogId(rs.getLong("daily_log_id"));
                d.setTrackerId(rs.getLong("tracker_id"));
                d.setLogDate(rs.getDate("log_date").toLocalDate());
                d.setTotalMinutes(rs.getInt("total_minutes"));
                d.setTopArtist(rs.getString("top_artist"));
                d.setTopGenre(rs.getString("top_genre"));
                return d;
            }
        }
    }

    public List<DailyListeningLog> getByTracker(long trackerId) throws SQLException {
        String sql = "SELECT daily_log_id, tracker_id, log_date, total_minutes, top_artist, top_genre " +
                     "FROM daily_listening_log WHERE tracker_id = ? ORDER BY log_date";
        List<DailyListeningLog> out = new ArrayList<>();
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, trackerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DailyListeningLog d = new DailyListeningLog();
                    d.setDailyLogId(rs.getLong("daily_log_id"));
                    d.setTrackerId(rs.getLong("tracker_id"));
                    d.setLogDate(rs.getDate("log_date").toLocalDate());
                    d.setTotalMinutes(rs.getInt("total_minutes"));
                    d.setTopArtist(rs.getString("top_artist"));
                    d.setTopGenre(rs.getString("top_genre"));
                    out.add(d);
                }
            }
        }
        return out;
    }



    public List<DailyListeningLog> getAll() throws SQLException {
        String sql = "SELECT daily_log_id, tracker_id, log_date, total_minutes, top_artist, top_genre " +
                     "FROM daily_listening_log ORDER BY log_date";
        List<DailyListeningLog> out = new ArrayList<>();
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DailyListeningLog d = new DailyListeningLog();
                d.setDailyLogId(rs.getLong("daily_log_id"));
                d.setTrackerId(rs.getLong("tracker_id"));
                d.setLogDate(rs.getDate("log_date").toLocalDate());
                d.setTotalMinutes(rs.getInt("total_minutes"));
                d.setTopArtist(rs.getString("top_artist"));
                d.setTopGenre(rs.getString("top_genre"));
                out.add(d);
            }
        }
        return out;
    }
    public boolean update(long dailyLogId, int totalMinutes, String topArtist, String topGenre) throws SQLException {
        String sql = "UPDATE daily_listening_log SET total_minutes = ?, top_artist = ?, top_genre = ? " +
                     "WHERE daily_log_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, totalMinutes);
            ps.setString(2, topArtist);
            ps.setString(3, topGenre);
            ps.setLong(4, dailyLogId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long dailyLogId) throws SQLException {
        String sql = "DELETE FROM daily_listening_log WHERE daily_log_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, dailyLogId);
            return ps.executeUpdate() == 1;
        }
    }
}
