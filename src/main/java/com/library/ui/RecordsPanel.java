package com.library.ui;

import com.library.model.Fine;
import com.library.model.IssuedBook;
import com.library.service.FineService;
import com.library.service.IssueService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RecordsPanel extends JPanel {

    private IssueService issueService;
    private FineService fineService;

    private JTable recordsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> viewCombo;
    private JButton refreshButton;

    public RecordsPanel() {
        this.issueService = new IssueService();
        this.fineService = new FineService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initUI();
    }

    private void initUI() {
        // Controls Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        topPanel.add(new JLabel("View Records for: "));
        
        viewCombo = new JComboBox<>(new String[]{"All Issued Books", "Returned Books", "Overdue / Fines"});
        topPanel.add(viewCombo);
        
        refreshButton = new JButton("Refresh Data");
        topPanel.add(refreshButton);
        
        add(topPanel, BorderLayout.NORTH);

        // Table Panel Setup
        tableModel = new DefaultTableModel();
        recordsTable = new JTable(tableModel);
        recordsTable.setEnabled(false);

        JScrollPane scrollPane = new JScrollPane(recordsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        refreshButton.addActionListener(e -> loadData());
        viewCombo.addActionListener(e -> loadData());
        
        // Initial load
        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        
        String selection = (String) viewCombo.getSelectedItem();
        
        if ("Overdue / Fines".equals(selection)) {
            // Load Fines
            String[] fineColumns = {"Fine ID", "User ID", "Amount (₹)", "Status"};
            tableModel.setColumnIdentifiers(fineColumns);
            
            List<Fine> fines = fineService.getAllFines();
            for (Fine fine : fines) {
                tableModel.addRow(new Object[]{
                        fine.getFineId(), fine.getUserId(), fine.getAmount(), fine.getStatus()
                });
            }
        } else {
            // Load Issue Records
            String[] issueColumns = {"Issue ID", "Book ID", "User ID", "Issue Date", "Due Date", "Return Date", "Status"};
            tableModel.setColumnIdentifiers(issueColumns);
            
            List<IssuedBook> issuedBooks = issueService.getAllIssuedBooks();
            
            for (IssuedBook ib : issuedBooks) {
                boolean isReturned = ib.getReturnDate() != null;
                
                // Filter logic
                if ("Returned Books".equals(selection) && !isReturned) {
                    continue; // Skip active issues
                }
                
                String status = isReturned ? "Returned" : "Currently Issued";
                
                tableModel.addRow(new Object[]{
                        ib.getIssueId(), ib.getBookId(), ib.getUserId(),
                        ib.getIssueDate(), ib.getDueDate(), 
                        (isReturned ? ib.getReturnDate() : "Not Returned"),
                        status
                });
            }
        }
    }
}
