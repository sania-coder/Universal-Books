package com.library.ui;

import com.library.model.Book;
import com.library.service.BookService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchPanel extends JPanel {

    private BookService bookService;
    private JTable searchTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private JButton searchButton;

    public SearchPanel() {
        this.bookService = new BookService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initUI();
    }

    private void initUI() {
        // Search Bar Panel
        JPanel topPanel = new JPanel(new FlowLayout());
        
        topPanel.add(new JLabel("Search by:"));
        
        filterCombo = new JComboBox<>(new String[]{"Title", "Author", "Category", "Book ID"});
        topPanel.add(filterCombo);
        
        searchField = new JTextField(30);
        topPanel.add(searchField);
        
        searchButton = new JButton("Search Search");
        topPanel.add(searchButton);
        
        add(topPanel, BorderLayout.NORTH);

        // Results Table Setup
        String[] columnNames = {"Book ID", "Title", "Author", "Category", "Publisher", "Year", "Availability"};
        tableModel = new DefaultTableModel(columnNames, 0);
        searchTable = new JTable(tableModel);
        searchTable.setEnabled(false); // Read-only

        JScrollPane scrollPane = new JScrollPane(searchTable);
        add(scrollPane, BorderLayout.CENTER);

        searchButton.addActionListener(e -> performSearch());
        
        // Initial load
        performSearch();
    }

    private void performSearch() {
        tableModel.setRowCount(0); // clear existing
        
        String keyword = searchField.getText().trim();
        String filterBy = (String) filterCombo.getSelectedItem();
        
        List<Book> books = bookService.searchBooks(keyword, filterBy);
        
        for (Book book : books) {
            String availability = book.getQuantity() > 0 ? "Available (" + book.getQuantity() + ")" : "Out of Stock";
            tableModel.addRow(new Object[]{
                    book.getBookId(), book.getTitle(), book.getAuthor(),
                    book.getCategory(), book.getPublisher(), book.getYear(), availability
            });
        }
        
        if (books.isEmpty() && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books found matching the search criteria.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
