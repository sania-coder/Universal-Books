package com.library.ui;

import com.library.model.Book;
import com.library.service.BookService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookManagementPanel extends JPanel {

    private BookService bookService;
    private JTable bookTable;
    private DefaultTableModel tableModel;

    private JTextField idField, titleField, authorField, categoryField, publisherField, yearField, quantityField;
    private JButton addButton, updateButton, deleteButton;

    public BookManagementPanel() {
        this.bookService = new BookService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initUI();
        loadBooks();
    }

    private void initUI() {
        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Details"));

        formPanel.add(new JLabel("Book ID (Auto for Add):"));
        idField = new JTextField();
        idField.setEditable(false);
        formPanel.add(idField);

        formPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        formPanel.add(titleField);

        formPanel.add(new JLabel("Author:"));
        authorField = new JTextField();
        formPanel.add(authorField);

        formPanel.add(new JLabel("Category:"));
        categoryField = new JTextField();
        formPanel.add(categoryField);

        formPanel.add(new JLabel("Publisher:"));
        publisherField = new JTextField();
        formPanel.add(publisherField);

        formPanel.add(new JLabel("Year:"));
        yearField = new JTextField();
        formPanel.add(yearField);

        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);

        add(formPanel, BorderLayout.NORTH);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add Book");
        updateButton = new JButton("Update Book");
        deleteButton = new JButton("Delete Book");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        
        // Wrap form and buttons
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Table Panel
        String[] columnNames = {"Book ID", "Title", "Author", "Category", "Publisher", "Year", "Quantity"};
        tableModel = new DefaultTableModel(columnNames, 0);
        bookTable = new JTable(tableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && bookTable.getSelectedRow() != -1) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(bookTable);
        add(scrollPane, BorderLayout.CENTER);

        // Action Listeners
        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        List<Book> books = bookService.getAllBooks();
        for (Book book : books) {
            tableModel.addRow(new Object[]{
                    book.getBookId(), book.getTitle(), book.getAuthor(),
                    book.getCategory(), book.getPublisher(), book.getYear(), book.getQuantity()
            });
        }
    }

    private void populateFormFromSelection() {
        int row = bookTable.getSelectedRow();
        idField.setText(tableModel.getValueAt(row, 0).toString());
        titleField.setText(tableModel.getValueAt(row, 1).toString());
        authorField.setText(tableModel.getValueAt(row, 2).toString());
        categoryField.setText(tableModel.getValueAt(row, 3).toString());
        publisherField.setText(tableModel.getValueAt(row, 4).toString());
        yearField.setText(tableModel.getValueAt(row, 5).toString());
        quantityField.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        idField.setText("");
        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        publisherField.setText("");
        yearField.setText("");
        quantityField.setText("");
    }

    private void addBook() {
        try {
            Book book = new Book(
                    0, titleField.getText(), authorField.getText(),
                    categoryField.getText(), publisherField.getText(),
                    Integer.parseInt(yearField.getText()), Integer.parseInt(quantityField.getText())
            );
            if (bookService.addBook(book)) {
                JOptionPane.showMessageDialog(this, "Book added successfully.");
                clearForm();
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add book.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year and Quantity must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBook() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a book to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Book book = new Book(
                    Integer.parseInt(idField.getText()), titleField.getText(), authorField.getText(),
                    categoryField.getText(), publisherField.getText(),
                    Integer.parseInt(yearField.getText()), Integer.parseInt(quantityField.getText())
            );
            if (bookService.updateBook(book)) {
                JOptionPane.showMessageDialog(this, "Book updated successfully.");
                clearForm();
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update book.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Year and Quantity must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBook() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int bookId = Integer.parseInt(idField.getText());
            if (bookService.deleteBook(bookId)) {
                JOptionPane.showMessageDialog(this, "Book deleted successfully.");
                clearForm();
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete book.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
