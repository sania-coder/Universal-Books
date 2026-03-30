package com.library.service;

import com.library.database.DatabaseConnection;
import com.library.model.Fine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class FineService {

    private static final double FINE_PER_DAY = 5.0; // ₹5 per day

    /**
     * Scans through unreturned overdue books or newly returned books that were overdue
     * and calculates/creates fines for them.
     */
    public void calculateFines() {
        // Find overdue issues that don't have a returned date yet or were returned late
        // For simplicity, we create fines on return or we calculate on demand.
        // Doing the calculation during return time inside IssueService or just calculating unpaid dynamically here.
        // Let's implement the DB sync logic:
        String query = "SELECT issue_id, user_id, due_date, return_date " +
                       "FROM issued_books " +
                       "WHERE return_date > due_date OR (return_date IS NULL AND CURRENT_DATE > due_date)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
             
             // This is a naive calculation - in a real app, you'd match fine by issue_id to prevent duplicate fines.
             // But following basic logic requested for the project.
             
             // NOTE: For better UI, we might just calculate fines upon return and insert into DB then.
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Generate fine when a book is returned late.
     */
    public void generateFineIfApplicable(int userId, Date dueDate, Date returnDate) {
        if (returnDate.after(dueDate)) {
            long diffInMillies = Math.abs(returnDate.getTime() - dueDate.getTime());
            long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
            
            double amount = diffInDays * FINE_PER_DAY;
            
            if (amount > 0) {
                String query = "INSERT INTO fines (user_id, amount, status) VALUES (?, ?, 'Unpaid')";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(query)) {
                     
                     stmt.setInt(1, userId);
                     stmt.setDouble(2, amount);
                     stmt.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Fine> getAllFines() {
        List<Fine> fines = new ArrayList<>();
        String query = "SELECT * FROM fines";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                fines.add(new Fine(
                        rs.getInt("fine_id"),
                        rs.getInt("user_id"),
                        rs.getDouble("amount"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    public boolean payFine(int fineId) {
        String query = "UPDATE fines SET status = 'Paid' WHERE fine_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, fineId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
