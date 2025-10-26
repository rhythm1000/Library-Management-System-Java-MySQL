package com.library.dao;

import com.library.db.Database;
import com.library.models.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDAO {

    public void addBook(Book b) throws SQLException {
        String sql = "INSERT INTO book(title,author,publisher,year,status) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, b.getTitle());
            p.setString(2, b.getAuthor());
            p.setString(3, b.getPublisher());
            p.setInt(4, b.getYear());
            p.setString(5, b.getStatus());
            p.executeUpdate();
        }
    }

    public Optional<Book> findById(int id) throws SQLException {
        String sql = "SELECT * FROM book WHERE book_id = ?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    Book b = new Book();
                    b.setBookId(rs.getInt("book_id"));
                    b.setTitle(rs.getString("title"));
                    b.setAuthor(rs.getString("author"));
                    b.setPublisher(rs.getString("publisher"));
                    b.setYear(rs.getInt("year"));
                    b.setStatus(rs.getString("status"));
                    return Optional.of(b);
                }
            }
        }
        return Optional.empty();
    }

    public List<Book> searchByTitle(String q) throws SQLException {
        String sql = "SELECT * FROM book WHERE title LIKE ?";
        List<Book> out = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, "%" + q + "%");
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    Book b = new Book();
                    b.setBookId(rs.getInt("book_id"));
                    b.setTitle(rs.getString("title"));
                    b.setAuthor(rs.getString("author"));
                    b.setPublisher(rs.getString("publisher"));
                    b.setYear(rs.getInt("year"));
                    b.setStatus(rs.getString("status"));
                    out.add(b);
                }
            }
        }
        return out;
    }

    public void updateStatus(int bookId, String status) throws SQLException {
        String sql = "UPDATE book SET status = ? WHERE book_id = ?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, status);
            p.setInt(2, bookId);
            p.executeUpdate();
        }
    }
}
