package com.example.musictracker.dao;

import com.example.musictracker.db.DbUtil;
import com.example.musictracker.model.ListeningSession;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ListeningSessionDao {

    public ListeningSession create(long dailyLogId, LocalDateTime start, LocalDateTime end,
                                  int minutes, String artist, String genre) throws SQLException {
        String sql = "INSERT INTO listening_session (daily_log_id, start_time, end_time, minutes, artist, genre) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, dailyLogId);
            ps.setTimestamp(2, Timestamp.valueOf(start));
            ps.setTimestamp(3, Timestamp.valueOf(end));
            ps.setInt(4, minutes);
            ps.setString(5, artist);
            ps.setString(6, genre);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return getById(keys.getLong(1));
            }
        }
    }

    public ListeningSession getById(long sessionId) throws SQLException {
        String sql = "SELECT session_id, daily_log_id, start_time, end_time, minutes, artist, genre " +
                     "FROM listening_session WHERE session_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ListeningSession s = new ListeningSession();
                s.setSessionId(rs.getLong("session_id"));
                s.setDailyLogId(rs.getLong("daily_log_id"));
                Timestamp st = rs.getTimestamp("start_time");
                Timestamp et = rs.getTimestamp("end_time");
                s.setStartTime(st == null ? null : st.toLocalDateTime());
                s.setEndTime(et == null ? null : et.toLocalDateTime());
                s.setMinutes(rs.getInt("minutes"));
                s.setArtist(rs.getString("artist"));
                s.setGenre(rs.getString("genre"));
                return s;
            }
        }
    }

    public List<ListeningSession> getByDailyLog(long dailyLogId) throws SQLException {
        String sql = "SELECT session_id, daily_log_id, start_time, end_time, minutes, artist, genre " +
                     "FROM listening_session WHERE daily_log_id = ? ORDER BY start_time";
        List<ListeningSession> out = new ArrayList<>();
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, dailyLogId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ListeningSession s = new ListeningSession();
                    s.setSessionId(rs.getLong("session_id"));
                    s.setDailyLogId(rs.getLong("daily_log_id"));
                    Timestamp st = rs.getTimestamp("start_time");
                    Timestamp et = rs.getTimestamp("end_time");
                    s.setStartTime(st == null ? null : st.toLocalDateTime());
                    s.setEndTime(et == null ? null : et.toLocalDateTime());
                    s.setMinutes(rs.getInt("minutes"));
                    s.setArtist(rs.getString("artist"));
                    s.setGenre(rs.getString("genre"));
                    out.add(s);
                }
            }
        }
        return out;
    }



    public List<ListeningSession> getAll() throws SQLException {
        String sql = "SELECT session_id, daily_log_id, start_time, end_time, minutes, artist, genre " +
                     "FROM listening_session ORDER BY start_time";
        List<ListeningSession> out = new ArrayList<>();
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ListeningSession s = new ListeningSession();
                s.setSessionId(rs.getLong("session_id"));
                s.setDailyLogId(rs.getLong("daily_log_id"));
                Timestamp st = rs.getTimestamp("start_time");
                Timestamp et = rs.getTimestamp("end_time");
                s.setStartTime(st == null ? null : st.toLocalDateTime());
                s.setEndTime(et == null ? null : et.toLocalDateTime());
                s.setMinutes(rs.getInt("minutes"));
                s.setArtist(rs.getString("artist"));
                s.setGenre(rs.getString("genre"));
                out.add(s);
            }
        }
        return out;
    }
    public boolean update(long sessionId, LocalDateTime start, LocalDateTime end,
                          int minutes, String artist, String genre) throws SQLException {
        String sql = "UPDATE listening_session SET start_time = ?, end_time = ?, minutes = ?, artist = ?, genre = ? " +
                     "WHERE session_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(start));
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setInt(3, minutes);
            ps.setString(4, artist);
            ps.setString(5, genre);
            ps.setLong(6, sessionId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long sessionId) throws SQLException {
        String sql = "DELETE FROM listening_session WHERE session_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            return ps.executeUpdate() == 1;
        }
    }
}
