package com.library.ui;

import com.library.model.User;
import com.library.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementPanel extends JPanel {

    private UserService userService;
    private JTable userTable;
    private DefaultTableModel tableModel;

    private JTextField idField, nameField, emailField, phoneField, addressField, passwordField;
    private JComboBox<String> roleCombo;
    private JButton addButton, updateButton, deleteButton;

    public UserManagementPanel() {
        this.userService = new UserService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initUI();
        loadUsers();
    }

    private void initUI() {
        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("User Specifics"));

        formPanel.add(new JLabel("User ID (Auto for Add):"));
        idField = new JTextField();
        idField.setEditable(false);
        formPanel.add(idField);

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Address:"));
        addressField = new JTextField();
        formPanel.add(addressField);

        formPanel.add(new JLabel("Role:"));
        roleCombo = new JComboBox<>(new String[]{"Student", "Admin"});
        formPanel.add(roleCombo);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JTextField();
        formPanel.add(passwordField);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add User");
        updateButton = new JButton("Update User");
        deleteButton = new JButton("Delete User");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Table Panel
        String[] columnNames = {"User ID", "Name", "Email", "Phone", "Address", "Role", "Password"};
        tableModel = new DefaultTableModel(columnNames, 0);
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() != -1) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(userTable);
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = userService.getAllUsers();
        for (User user : users) {
            tableModel.addRow(new Object[]{
                    user.getUserId(), user.getName(), user.getEmail(),
                    user.getPhone(), user.getAddress(), user.getRole(), user.getPassword()
            });
        }
    }

    private void populateFormFromSelection() {
        int row = userTable.getSelectedRow();
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        emailField.setText(tableModel.getValueAt(row, 2).toString());
        phoneField.setText(tableModel.getValueAt(row, 3).toString());
        addressField.setText(tableModel.getValueAt(row, 4).toString());
        roleCombo.setSelectedItem(tableModel.getValueAt(row, 5).toString());
        passwordField.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        roleCombo.setSelectedIndex(0);
        passwordField.setText("");
    }

    private void addUser() {
        User user = new User(
                0, nameField.getText(), emailField.getText(),
                phoneField.getText(), addressField.getText(),
                roleCombo.getSelectedItem().toString(), passwordField.getText()
        );
        if (userService.addUser(user)) {
            JOptionPane.showMessageDialog(this, "User added successfully.");
            clearForm();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add user.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateUser() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a user to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = new User(
                Integer.parseInt(idField.getText()), nameField.getText(), emailField.getText(),
                phoneField.getText(), addressField.getText(),
                roleCombo.getSelectedItem().toString(), passwordField.getText()
        );
        if (userService.updateUser(user)) {
            JOptionPane.showMessageDialog(this, "User updated successfully.");
            clearForm();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update user.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int userId = Integer.parseInt(idField.getText());
            if (userService.deleteUser(userId)) {
                JOptionPane.showMessageDialog(this, "User deleted successfully.");
                clearForm();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
