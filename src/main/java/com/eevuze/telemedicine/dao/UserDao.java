package com.eevuze.telemedicine.dao;

import com.eevuze.telemedicine.model.Role;
import com.eevuze.telemedicine.model.User;
import com.eevuze.telemedicine.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDao {
    public Optional<User> authenticate(String username, String rawPassword, Role selectedRole) {
        String sql = """
            SELECT id, username, role, full_name, specialization
            FROM users
            WHERE username = ? AND password_hash = ? AND role = ?
            """;

        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.sha256(rawPassword));
            ps.setString(3, selectedRole.name());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    Role.valueOf(rs.getString("role")),
                    rs.getString("full_name"),
                    rs.getString("specialization")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Authentication query failed.", e);
        }
        return Optional.empty();
    }
}
