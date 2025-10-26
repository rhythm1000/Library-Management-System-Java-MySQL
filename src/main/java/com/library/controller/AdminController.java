package com.library.controller;

import com.library.db.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminController {

    public boolean login(String username, String password) {
        String sql = "SELECT password_hash FROM admin WHERE username = ?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username);
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password_hash");
                    // For demo: stored password is in plain text. In real projects, compare BCrypt hashes.
                    return stored.equals(password);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
