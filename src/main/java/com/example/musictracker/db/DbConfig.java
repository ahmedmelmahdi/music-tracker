package com.example.musictracker.db;

/**
 * Database configuration (update USERNAME and PASSWORD for your MySQL).
 */
public final class DbConfig {

    public static final String JDBC_URL =
            "jdbc:mysql://localhost:3306/music_tracker_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    public static final String USERNAME = "root";
    public static final String PASSWORD = "Mandour@2015";

    private DbConfig() { }
}
