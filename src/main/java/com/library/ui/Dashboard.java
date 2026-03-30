package com.library.ui;

import com.library.model.User;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.UserService;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private User currentUser;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    
    // Services for metrics
    private BookService bookService;
    private UserService userService;
    private IssueService issueService;

    public Dashboard(User user) {
        this.currentUser = user;
        this.bookService = new BookService();
        this.userService = new UserService();
        this.issueService = new IssueService();

        setTitle("Library Management System - Dashboard (" + currentUser.getRole() + ")");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Top Navigation / Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setPreferredSize(new Dimension(1000, 60));
        
        JLabel titleLabel = new JLabel("  Library Management System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        
        JLabel userLabel = new JLabel("Welcome, " + currentUser.getName() + "  ");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = new JPanel(new GridLayout(10, 1, 5, 5));
        sidebar.setPreferredSize(new Dimension(200, 700));
        sidebar.setBackground(new Color(52, 73, 94));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnHome = createSidebarButton("Home");
        JButton btnBooks = createSidebarButton("Manage Books");
        JButton btnUsers = createSidebarButton("Manage Users");
        JButton btnIssue = createSidebarButton("Issue Book");
        JButton btnReturn = createSidebarButton("Return Book");
        JButton btnSearch = createSidebarButton("Search Books");
        JButton btnRecords = createSidebarButton("Records & History");
        JButton btnLogout = createSidebarButton("Logout");

        if (currentUser.getRole().equals("Admin")) {
            sidebar.add(btnHome);
            sidebar.add(btnBooks);
            sidebar.add(btnUsers);
            sidebar.add(btnIssue);
            sidebar.add(btnReturn);
            sidebar.add(btnSearch);
            sidebar.add(btnRecords);
        } else {
            // Student view
            sidebar.add(btnHome);
            sidebar.add(btnSearch);
        }
        sidebar.add(new JLabel()); // Spacer
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // Main Content Area with CardLayout
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        // Home Panel (Metrics)
        mainContentPanel.add(createHomePanel(), "Home");
        mainContentPanel.add(new BookManagementPanel(), "Manage Books");
        mainContentPanel.add(new UserManagementPanel(), "Manage Users");
        mainContentPanel.add(new IssueBookWindow(), "Issue Book");
        mainContentPanel.add(new ReturnBookWindow(), "Return Book");
        mainContentPanel.add(new SearchPanel(), "Search Books");
        mainContentPanel.add(new RecordsPanel(), "Records & History");

        add(mainContentPanel, BorderLayout.CENTER);

        // Sidebar Button Actions
        btnHome.addActionListener(e -> {
            // Refresh Home Data by removing old and adding new
            for (Component comp : mainContentPanel.getComponents()) {
                if ("HomePanel".equals(comp.getName())) {
                    mainContentPanel.remove(comp);
                    break;
                }
            }
            mainContentPanel.add(createHomePanel(), "Home");
            cardLayout.show(mainContentPanel, "Home");
        });
        btnBooks.addActionListener(e -> cardLayout.show(mainContentPanel, "Manage Books"));
        btnUsers.addActionListener(e -> cardLayout.show(mainContentPanel, "Manage Users"));
        btnIssue.addActionListener(e -> cardLayout.show(mainContentPanel, "Issue Book"));
        btnReturn.addActionListener(e -> cardLayout.show(mainContentPanel, "Return Book"));
        btnSearch.addActionListener(e -> cardLayout.show(mainContentPanel, "Search Books"));
        btnRecords.addActionListener(e -> cardLayout.show(mainContentPanel, "Records & History"));
        
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginWindow().setVisible(true);
        });
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(52, 73, 94));
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(52, 73, 94));
            }
        });
        
        return button;
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setName("HomePanel");
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        panel.add(createMetricCard("Total Books", String.valueOf(bookService.getTotalBooksCount()), new Color(39, 174, 96)));
        panel.add(createMetricCard("Registered Users", String.valueOf(userService.getTotalUsersCount()), new Color(142, 68, 173)));
        panel.add(createMetricCard("Issued Books", String.valueOf(issueService.getCurrentlyIssuedCount()), new Color(230, 126, 34)));
        panel.add(createMetricCard("Returned Books", String.valueOf(issueService.getReturnedCount()), new Color(41, 128, 185)));

        return panel;
    }

    private JPanel createMetricCard(String title, String value, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createLineBorder(bgColor.darker(), 2));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 48));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }
}
