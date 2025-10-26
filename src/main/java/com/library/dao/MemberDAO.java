package com.library.dao;

import com.library.db.Database;
import com.library.models.Member;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemberDAO {

    public int addMember(Member m) throws SQLException {
        String sql = "INSERT INTO member(name,email,phone,active) VALUES(?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, m.getName());
            p.setString(2, m.getEmail());
            p.setString(3, m.getPhone());
            p.setBoolean(4, m.isActive());
            p.executeUpdate();
            try (ResultSet rs = p.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public Optional<Member> findById(int id) throws SQLException {
        String sql = "SELECT * FROM member WHERE member_id = ?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    Member m = new Member();
                    m.setMemberId(rs.getInt("member_id"));
                    m.setName(rs.getString("name"));
                    m.setEmail(rs.getString("email"));
                    m.setPhone(rs.getString("phone"));
                    m.setActive(rs.getBoolean("active"));
                    return Optional.of(m);
                }
            }
        }
        return Optional.empty();
    }

    public List<Member> searchByName(String q) throws SQLException {
        String sql = "SELECT * FROM member WHERE name LIKE ?";
        List<Member> out = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, "%" + q + "%");
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    Member m = new Member();
                    m.setMemberId(rs.getInt("member_id"));
                    m.setName(rs.getString("name"));
                    m.setEmail(rs.getString("email"));
                    m.setPhone(rs.getString("phone"));
                    m.setActive(rs.getBoolean("active"));
                    out.add(m);
                }
            }
        }
        return out;
    }
}
