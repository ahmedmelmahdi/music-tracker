package com.example.musictracker.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections using DbConfig.
 */
public final class DbUtil {

    private DbUtil() { }

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(DbConfig.JDBC_URL, DbConfig.USERNAME, DbConfig.PASSWORD);
    }
}
