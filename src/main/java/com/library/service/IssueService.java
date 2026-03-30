package com.library.service;

import com.library.database.DatabaseConnection;
import com.library.model.IssuedBook;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IssueService {

    public boolean issueBook(int bookId, int userId, Date issueDate, Date dueDate) throws Exception {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // 1. Check book availability
            String checkQuery = "SELECT quantity FROM books WHERE book_id = ? AND quantity > 0";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();
                if (!rs.next()) {
                    throw new Exception("Book not available or out of stock.");
                }
            }
            
            // 2. Insert issue record
            String issueQuery = "INSERT INTO issued_books (book_id, user_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
            try (PreparedStatement issueStmt = conn.prepareStatement(issueQuery)) {
                issueStmt.setInt(1, bookId);
                issueStmt.setInt(2, userId);
                issueStmt.setDate(3, issueDate);
                issueStmt.setDate(4, dueDate);
                issueStmt.executeUpdate();
            }
            
            // 3. Reduce book quantity
            String updateQuery = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }
            
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            throw new Exception("Error during book issue: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public boolean returnBook(int issueId, Date returnDate) throws Exception {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // 1. Retrieve issue record to get book_id
            int bookId = -1;
            String getRecordQuery = "SELECT book_id, return_date FROM issued_books WHERE issue_id = ?";
            try (PreparedStatement getRecordStmt = conn.prepareStatement(getRecordQuery)) {
                getRecordStmt.setInt(1, issueId);
                ResultSet rs = getRecordStmt.executeQuery();
                if (rs.next()) {
                    if (rs.getDate("return_date") != null) {
                        throw new Exception("Book is already returned.");
                    }
                    bookId = rs.getInt("book_id");
                } else {
                    throw new Exception("Issue record not found.");
                }
            }
            
            // 2. Update return date
            String returnQuery = "UPDATE issued_books SET return_date = ? WHERE issue_id = ?";
            try (PreparedStatement returnStmt = conn.prepareStatement(returnQuery)) {
                returnStmt.setDate(1, returnDate);
                returnStmt.setInt(2, issueId);
                returnStmt.executeUpdate();
            }
            
            // 3. Increase book quantity
            if (bookId != -1) {
                String updateQuery = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                    updateStmt.setInt(1, bookId);
                    updateStmt.executeUpdate();
                }
            }
            
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            throw new Exception("Error returning book: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public List<IssuedBook> getAllIssuedBooks() {
        List<IssuedBook> issuedBooks = new ArrayList<>();
        String query = "SELECT * FROM issued_books";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                issuedBooks.add(new IssuedBook(
                        rs.getInt("issue_id"),
                        rs.getInt("book_id"),
                        rs.getInt("user_id"),
                        rs.getDate("issue_date"),
                        rs.getDate("due_date"),
                        rs.getDate("return_date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return issuedBooks;
    }

    public int getCurrentlyIssuedCount() {
        String query = "SELECT COUNT(*) FROM issued_books WHERE return_date IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getReturnedCount() {
        String query = "SELECT COUNT(*) FROM issued_books WHERE return_date IS NOT NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
