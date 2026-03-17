package com.example.musictracker.dao;

import com.example.musictracker.db.DbUtil;
import com.example.musictracker.model.ListeningTracker;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ListeningTrackerDao {

    public ListeningTracker create(String name) throws SQLException {
        String sql = "INSERT INTO listening_tracker (name) VALUES (?)";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return getById(keys.getLong(1));
            }
        }
    }

    public ListeningTracker getById(long trackerId) throws SQLException {
        String sql = "SELECT tracker_id, name, created_at FROM listening_tracker WHERE tracker_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, trackerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ListeningTracker t = new ListeningTracker();
                t.setTrackerId(rs.getLong("tracker_id"));
                t.setName(rs.getString("name"));
                Timestamp ts = rs.getTimestamp("created_at");
                t.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
                return t;
            }
        }
    }

    public List<ListeningTracker> getAll() throws SQLException {
        String sql = "SELECT tracker_id, name, created_at FROM listening_tracker ORDER BY tracker_id";
        List<ListeningTracker> out = new ArrayList<>();
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ListeningTracker t = new ListeningTracker();
                t.setTrackerId(rs.getLong("tracker_id"));
                t.setName(rs.getString("name"));
                Timestamp ts = rs.getTimestamp("created_at");
                t.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
                out.add(t);
            }
        }
        return out;
    }

    public boolean updateName(long trackerId, String newName) throws SQLException {
        String sql = "UPDATE listening_tracker SET name = ? WHERE tracker_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setLong(2, trackerId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(long trackerId) throws SQLException {
        String sql = "DELETE FROM listening_tracker WHERE tracker_id = ?";
        try (Connection conn = DbUtil.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, trackerId);
            return ps.executeUpdate() == 1;
        }
    }
}
