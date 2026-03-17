package com.example.musictracker.app;

import com.example.musictracker.db.DbUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Verifies the app can connect to MySQL and read a simple query.
 */
public class DbConnectionTest {

    public static void main(String[] args) {
        try (Connection conn = DbUtil.openConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) AS c FROM listening_session")) {

            rs.next();
            int count = rs.getInt("c");
            System.out.println("CONNECTED ✅ listening_session rows = " + count);

        } catch (Exception e) {
            System.out.println("FAILED TO CONNECT ❌");
            e.printStackTrace();
        }
    }
}
