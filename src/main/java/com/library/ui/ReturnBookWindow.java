package com.library.ui;

import com.library.service.FineService;
import com.library.service.IssueService;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;

public class ReturnBookWindow extends JPanel {

    private IssueService issueService;
    private FineService fineService;

    private JTextField issueIdField;
    private JTextField returnDateField;
    private JTextField userIdField; // to calculate fines correctly
    private JTextField dueDateField; // used to calc fine manually if preferred, but we will lookup instead.
    private JButton returnButton;

    public ReturnBookWindow() {
        this.issueService = new IssueService();
        this.fineService = new FineService();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        initUI();
    }

    private void initUI() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Return Book"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Issue ID:"), gbc);
        issueIdField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(issueIdField, gbc);
        
        // Let user optionally provide userid and duedate so fine calculation logic matches simpler db logic without extra joints.
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("User ID (for fines):"), gbc);
        userIdField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(userIdField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Original Due Date:"), gbc);
        dueDateField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(dueDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Return Date (YYYY-MM-DD):"), gbc);
        returnDateField = new JTextField(LocalDate.now().toString(), 15);
        gbc.gridx = 1;
        formPanel.add(returnDateField, gbc);


        returnButton = new JButton("Return Book");
        returnButton.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(returnButton, gbc);

        returnButton.addActionListener(e -> returnBook());

        JPanel centerPanel = new JPanel();
        centerPanel.add(formPanel);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private void returnBook() {
        try {
            int issueId = Integer.parseInt(issueIdField.getText());
            int userId = Integer.parseInt(userIdField.getText());
            Date dueDate = Date.valueOf(dueDateField.getText());
            Date returnDate = Date.valueOf(returnDateField.getText());

            if (issueService.returnBook(issueId, returnDate)) {
                // Check fine
                fineService.generateFineIfApplicable(userId, dueDate, returnDate);
                JOptionPane.showMessageDialog(this, "Book returned successfully.");
                clearForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Issue ID and User ID must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        issueIdField.setText("");
        userIdField.setText("");
        dueDateField.setText("");
        returnDateField.setText(LocalDate.now().toString());
    }
}
