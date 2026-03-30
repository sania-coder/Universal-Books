package com.library.ui;

import com.library.service.IssueService;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;

public class IssueBookWindow extends JPanel {

    private IssueService issueService;

    private JTextField bookIdField;
    private JTextField userIdField;
    private JTextField issueDateField;
    private JTextField dueDateField;
    private JButton issueButton;

    public IssueBookWindow() {
        this.issueService = new IssueService();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        initUI();
    }

    private void initUI() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Issue Book"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Book ID:"), gbc);
        bookIdField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(bookIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("User ID:"), gbc);
        userIdField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(userIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Issue Date (YYYY-MM-DD):"), gbc);
        issueDateField = new JTextField(LocalDate.now().toString(), 15);
        gbc.gridx = 1;
        formPanel.add(issueDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        dueDateField = new JTextField(LocalDate.now().plusDays(14).toString(), 15);
        gbc.gridx = 1;
        formPanel.add(dueDateField, gbc);

        issueButton = new JButton("Issue Book");
        issueButton.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        formPanel.add(issueButton, gbc);

        issueButton.addActionListener(e -> issueBook());

        // Center the form horizontally
        JPanel centerPanel = new JPanel();
        centerPanel.add(formPanel);
        
        add(centerPanel, BorderLayout.CENTER);
    }

    private void issueBook() {
        try {
            int bookId = Integer.parseInt(bookIdField.getText());
            int userId = Integer.parseInt(userIdField.getText());
            Date issueDate = Date.valueOf(issueDateField.getText());
            Date dueDate = Date.valueOf(dueDateField.getText());

            if (issueService.issueBook(bookId, userId, issueDate, dueDate)) {
                JOptionPane.showMessageDialog(this, "Book issued successfully.");
                clearForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Book ID and User ID must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        bookIdField.setText("");
        userIdField.setText("");
        issueDateField.setText(LocalDate.now().toString());
        dueDateField.setText(LocalDate.now().plusDays(14).toString());
    }
}
