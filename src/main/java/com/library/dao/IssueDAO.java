package com.library.dao;

import com.library.db.Database;

import java.sql.*;
import java.time.LocalDate;

public class IssueDAO {

    public boolean issueBook(int bookId, int memberId, LocalDate dueDate) throws SQLException {
        String checkSql = "SELECT status FROM book WHERE book_id = ? FOR UPDATE";
        String issueSql = "INSERT INTO issue_record (book_id, member_id, issue_date, due_date, status) VALUES(?,?,?,?, 'Issued')";
        String updateBook = "UPDATE book SET status='Issued' WHERE book_id = ?";

        try (Connection c = Database.getConnection()) {
            try {
                c.setAutoCommit(false);
                try (PreparedStatement check = c.prepareStatement(checkSql)) {
                    check.setInt(1, bookId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                        String status = rs.getString("status");
                        if ("Issued".equalsIgnoreCase(status)) { c.rollback(); return false; }
                    }
                }

                try (PreparedStatement p = c.prepareStatement(issueSql)) {
                    p.setInt(1, bookId);
                    p.setInt(2, memberId);
                    p.setDate(3, Date.valueOf(LocalDate.now()));
                    p.setDate(4, Date.valueOf(dueDate));
                    p.executeUpdate();
                }

                try (PreparedStatement ub = c.prepareStatement(updateBook)) {
                    ub.setInt(1, bookId);
                    ub.executeUpdate();
                }

                c.commit();
                return true;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public boolean returnBook(int issueId) throws SQLException {
        String getIssue = "SELECT book_id FROM issue_record WHERE issue_id = ? AND status='Issued' FOR UPDATE";
        String updateIssue = "UPDATE issue_record SET return_date=?, status='Returned' WHERE issue_id = ?";
        String updateBook = "UPDATE book SET status='Available' WHERE book_id = ?";

        try (Connection c = Database.getConnection()) {
            try {
                c.setAutoCommit(false);
                int bookId;
                try (PreparedStatement g = c.prepareStatement(getIssue)) {
                    g.setInt(1, issueId);
                    try (ResultSet rs = g.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                        bookId = rs.getInt("book_id");
                    }
                }

                try (PreparedStatement u = c.prepareStatement(updateIssue)) {
                    u.setDate(1, Date.valueOf(LocalDate.now()));
                    u.setInt(2, issueId);
                    u.executeUpdate();
                }

                try (PreparedStatement ub = c.prepareStatement(updateBook)) {
                    ub.setInt(1, bookId);
                    ub.executeUpdate();
                }

                c.commit();
                return true;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
