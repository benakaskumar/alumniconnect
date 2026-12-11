package ui;

import exception.InvalidAlumniException;
import model.Alumni;
import model.Announcement;
import model.Event;
import service.AlumniOperations;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.Calendar;
import java.util.List;

/**
 * Phase 4 Graphical User Interface (Swing Desktop Application).
 * Provides full UI for:
 * - Alumni Directory with keyword search and graduation year filtering
 * - Batchmates Finder
 * - Secure Registration with live input validation
 * - Alumni & Admin Authentication
 * - Profile updates
 * - Campus Events and Announcements
 * - Administrator Verification and Record Management Portal
 */
public class AlumniDesktopApp extends JFrame {

    private final AlumniOperations service;
    private Alumni currentLoggedInUser = null;

    // UI Components
    private JLabel statusLabel;
    private JLabel currentUserLabel;
    private JButton logoutButton;
    private JTabbedPane tabbedPane;

    // Directory Tab
    private JTextField searchField;
    private JComboBox<String> yearFilterCombo;
    private DefaultTableModel directoryTableModel;
    private JTable directoryTable;

    // Batchmates Tab
    private JComboBox<String> batchmatesYearCombo;
    private DefaultTableModel batchmatesTableModel;

    // Registration Tab
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JTextField regNameField;
    private JTextField regEmailField;
    private JTextField regYearField;
    private JTextField regDeptField;
    private JTextField regOccupationField;
    private JTextField regCompanyField;

    // Login / Profile Tab
    private JPanel loginContainerPanel;
    private CardLayout loginCardLayout;
    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    private JLabel profileNameLabel;
    private JLabel profileUsernameLabel;
    private JLabel profileEmailLabel;
    private JLabel profileYearLabel;
    private JLabel profileDeptLabel;
    private JTextField profileOccupationField;
    private JTextField profileCompanyField;

    // Announcements & Events Tab
    private DefaultListModel<String> announcementListModel;
    private DefaultTableModel eventsTableModel;

    // Admin Tab
    private JPanel adminContainerPanel;
    private CardLayout adminCardLayout;
    private DefaultTableModel pendingTableModel;
    private JTable pendingTable;
    private JTextField newAnnTitleField;
    private JTextArea newAnnBodyArea;
    private JTextField newEventTitleField;
    private JTextField newEventDateField;
    private JTextField newEventLocationField;

    public AlumniDesktopApp(AlumniOperations service) {
        super("College Alumni Networking System - Phase 4");
        this.service = service;

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);

        initUI();
        refreshAllData();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 1. Top Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 43, 73));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel titleSubPanel = new JPanel(new GridLayout(2, 1));
        titleSubPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Alumni Connect");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("College Alumni Networking System \u00b7 Reconnect \u00b7 Network \u00b7 Grow");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(180, 205, 237));

        titleSubPanel.add(titleLabel);
        titleSubPanel.add(subtitleLabel);
        headerPanel.add(titleSubPanel, BorderLayout.WEST);

        // User Auth Status in Header
        JPanel userHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userHeaderPanel.setOpaque(false);

        currentUserLabel = new JLabel("Not logged in");
        currentUserLabel.setForeground(new Color(230, 235, 245));
        currentUserLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setVisible(false);
        logoutButton.addActionListener(e -> performLogout());

        userHeaderPanel.add(currentUserLabel);
        userHeaderPanel.add(logoutButton);
        headerPanel.add(userHeaderPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        tabbedPane.addTab("  Alumni Directory  ", createDirectoryPanel());
        tabbedPane.addTab("  Batchmates  ", createBatchmatesPanel());
        tabbedPane.addTab("  Register Alumni  ", createRegistrationPanel());
        tabbedPane.addTab("  Login / Profile  ", createLoginProfilePanel());
        tabbedPane.addTab("  Announcements & Events  ", createAnnouncementsEventsPanel());
        tabbedPane.addTab("  Admin Portal  ", createAdminPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // 3. Bottom Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new EmptyBorder(6, 12, 6, 12));
        statusBar.setBackground(new Color(245, 246, 248));

        statusLabel = new JLabel("System Ready | Storage: XML Backend (data/alumni.xml)");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        statusBar.add(statusLabel, BorderLayout.WEST);

        JLabel demoHintLabel = new JLabel("Demo Logins: ananya / Demo@1234  |  admin / Admin@123");
        demoHintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        demoHintLabel.setForeground(new Color(120, 120, 120));
        statusBar.add(demoHintLabel, BorderLayout.EAST);

        add(statusBar, BorderLayout.SOUTH);
    }

    // =========================================================================
    // 1. Directory Tab
    // =========================================================================
    private JPanel createDirectoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Filter Controls
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Search & Filter Alumni"));

        filterPanel.add(new JLabel("Search Keyword:"));
        searchField = new JTextField(18);
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Batch Year:"));
        yearFilterCombo = new JComboBox<String>();
        yearFilterCombo.addItem("All");
        int curYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int y = curYear; y >= 1995; y--) {
            yearFilterCombo.addItem(String.valueOf(y));
        }
        filterPanel.add(yearFilterCombo);

        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshDirectory());
        filterPanel.add(searchBtn);

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            yearFilterCombo.setSelectedIndex(0);
            refreshDirectory();
        });
        filterPanel.add(resetBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Directory Table
        String[] columns = {"Username", "Full Name", "Batch", "Department", "Current Role", "Company", "Email"};
        directoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        directoryTable = new JTable(directoryTableModel);
        directoryTable.setRowHeight(26);
        directoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        directoryTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(new JScrollPane(directoryTable), BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton copyEmailBtn = new JButton("Copy Selected Email");
        copyEmailBtn.addActionListener(e -> {
            int row = directoryTable.getSelectedRow();
            if (row != -1) {
                String email = (String) directoryTableModel.getValueAt(row, 6);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(email), null);
                JOptionPane.showMessageDialog(this, "Copied email to clipboard: " + email, "Email Copied", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an alumnus from the table first.", "Selection Needed", JOptionPane.WARNING_MESSAGE);
            }
        });
        bottomBar.add(copyEmailBtn);

        JButton viewBatchBtn = new JButton("View This Batch");
        viewBatchBtn.addActionListener(e -> {
            int row = directoryTable.getSelectedRow();
            if (row != -1) {
                String year = String.valueOf(directoryTableModel.getValueAt(row, 2));
                batchmatesYearCombo.setSelectedItem(year);
                tabbedPane.setSelectedIndex(1);
            }
        });
        bottomBar.add(viewBatchBtn);

        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // 2. Batchmates Tab
    // =========================================================================
    private JPanel createBatchmatesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setBorder(BorderFactory.createTitledBorder("Find Classmates by Graduation Year"));

        topBar.add(new JLabel("Select Graduation Year:"));
        batchmatesYearCombo = new JComboBox<String>();
        int curYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int y = curYear; y >= 1995; y--) {
            batchmatesYearCombo.addItem(String.valueOf(y));
        }
        batchmatesYearCombo.setSelectedItem("2018");
        topBar.add(batchmatesYearCombo);

        JButton findBtn = new JButton("Find Batchmates");
        findBtn.addActionListener(e -> refreshBatchmates());
        topBar.add(findBtn);

        panel.add(topBar, BorderLayout.NORTH);

        String[] columns = {"Full Name", "Batch", "Department", "Occupation", "Company", "Email"};
        batchmatesTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(batchmatesTableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // 3. Registration Tab
    // =========================================================================
    private JPanel createRegistrationPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "New Alumni Registration",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14)),
                new EmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        regUsernameField = new JTextField(22);
        regPasswordField = new JPasswordField(22);
        regNameField = new JTextField(22);
        regEmailField = new JTextField(22);
        regYearField = new JTextField(22);
        regDeptField = new JTextField(22);
        regOccupationField = new JTextField(22);
        regCompanyField = new JTextField(22);

        int row = 0;
        addFormRow(formCard, gbc, row++, "Username:", regUsernameField, "e.g., rahul_m (min 3 chars)");
        addFormRow(formCard, gbc, row++, "Password:", regPasswordField, "8+ chars, 1 uppercase, 1 digit");
        addFormRow(formCard, gbc, row++, "Full Name:", regNameField, "e.g., Rahul Menon");
        addFormRow(formCard, gbc, row++, "Email Address:", regEmailField, "e.g., rahul@example.com");
        addFormRow(formCard, gbc, row++, "Graduation Year:", regYearField, "4-digit year (1980 - present)");
        addFormRow(formCard, gbc, row++, "Department:", regDeptField, "e.g., MCA, MBA, Computer Science");
        addFormRow(formCard, gbc, row++, "Current Occupation:", regOccupationField, "e.g., Software Engineer");
        addFormRow(formCard, gbc, row++, "Company / Location:", regCompanyField, "e.g., Infosys, Bengaluru");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton clearBtn = new JButton("Clear Form");
        clearBtn.addActionListener(e -> clearRegistrationForm());
        buttonPanel.add(clearBtn);

        JButton submitBtn = new JButton("Submit Registration");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        submitBtn.setBackground(new Color(30, 130, 76));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setOpaque(true);
        submitBtn.addActionListener(e -> performRegistration());
        buttonPanel.add(submitBtn);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formCard.add(buttonPanel, gbc);

        mainPanel.add(formCard);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(new JScrollPane(mainPanel), BorderLayout.CENTER);
        return wrapper;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field, String hint) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        JLabel hintLbl = new JLabel(hint);
        hintLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLbl.setForeground(Color.GRAY);
        panel.add(hintLbl, gbc);
    }

    // =========================================================================
    // 4. Login / Profile Tab
    // =========================================================================
    private JPanel createLoginProfilePanel() {
        loginContainerPanel = new JPanel();
        loginCardLayout = new CardLayout();
        loginContainerPanel.setLayout(loginCardLayout);

        // Card 1: Login Form
        JPanel loginCard = new JPanel(new GridBagLayout());
        loginCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel box = new JPanel(new GridBagLayout());
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Alumni & Administrator Login",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14)),
                new EmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        box.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        loginUsernameField = new JTextField(18);
        box.add(loginUsernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        box.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        loginPasswordField = new JPasswordField(18);
        box.add(loginPasswordField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginBtn.addActionListener(e -> performLogin());
        btnPanel.add(loginBtn);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        box.add(btnPanel, gbc);

        // Quick Helper Buttons
        JPanel helpers = new JPanel(new GridLayout(2, 1, 5, 5));
        helpers.setBorder(BorderFactory.createTitledBorder("Quick Demo Login"));

        JButton fillDemoAlumni = new JButton("Fill Demo Alumni (ananya / Demo@1234)");
        fillDemoAlumni.addActionListener(e -> {
            loginUsernameField.setText("ananya");
            loginPasswordField.setText("Demo@1234");
        });
        helpers.add(fillDemoAlumni);

        JButton fillDemoAdmin = new JButton("Fill Admin (admin / Admin@123)");
        fillDemoAdmin.addActionListener(e -> {
            loginUsernameField.setText("admin");
            loginPasswordField.setText("Admin@123");
        });
        helpers.add(fillDemoAdmin);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        box.add(helpers, gbc);

        loginCard.add(box);
        loginContainerPanel.add(loginCard, "LOGIN");

        // Card 2: Profile View
        JPanel profileCard = new JPanel(new GridBagLayout());
        JPanel pBox = new JPanel(new GridBagLayout());
        pBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "My Alumni Profile",
                        TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14)),
                new EmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints pGbc = new GridBagConstraints();
        pGbc.insets = new Insets(6, 6, 6, 6);
        pGbc.anchor = GridBagConstraints.WEST;

        profileNameLabel = new JLabel();
        profileUsernameLabel = new JLabel();
        profileEmailLabel = new JLabel();
        profileYearLabel = new JLabel();
        profileDeptLabel = new JLabel();
        profileOccupationField = new JTextField(18);
        profileCompanyField = new JTextField(18);

        int pRow = 0;
        addProfileRow(pBox, pGbc, pRow++, "Full Name:", profileNameLabel);
        addProfileRow(pBox, pGbc, pRow++, "Username:", profileUsernameLabel);
        addProfileRow(pBox, pGbc, pRow++, "Email:", profileEmailLabel);
        addProfileRow(pBox, pGbc, pRow++, "Graduation Batch:", profileYearLabel);
        addProfileRow(pBox, pGbc, pRow++, "Department:", profileDeptLabel);

        pGbc.gridx = 0; pGbc.gridy = pRow;
        pBox.add(new JLabel("Current Role:"), pGbc);
        pGbc.gridx = 1;
        pBox.add(profileOccupationField, pGbc);
        pRow++;

        pGbc.gridx = 0; pGbc.gridy = pRow;
        pBox.add(new JLabel("Company:"), pGbc);
        pGbc.gridx = 1;
        pBox.add(profileCompanyField, pGbc);
        pRow++;

        JButton saveProfileBtn = new JButton("Update Profile");
        saveProfileBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveProfileBtn.addActionListener(e -> {
            if (currentLoggedInUser != null) {
                service.updateProfile(currentLoggedInUser.getUsername(),
                        profileOccupationField.getText().trim(),
                        profileCompanyField.getText().trim());
                refreshDirectory();
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        pGbc.gridx = 0; pGbc.gridy = pRow;
        pGbc.gridwidth = 2;
        pGbc.anchor = GridBagConstraints.CENTER;
        pBox.add(saveProfileBtn, pGbc);

        profileCard.add(pBox);
        loginContainerPanel.add(profileCard, "PROFILE");

        loginCardLayout.show(loginContainerPanel, "LOGIN");
        return loginContainerPanel;
    }

    private void addProfileRow(JPanel panel, GridBagConstraints gbc, int row, String label, JLabel valueLabel) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(valueLabel, gbc);
    }

    // =========================================================================
    // 5. Announcements & Events Tab
    // =========================================================================
    private JPanel createAnnouncementsEventsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Announcements Panel (Left)
        JPanel annPanel = new JPanel(new BorderLayout(5, 5));
        annPanel.setBorder(BorderFactory.createTitledBorder("Campus Announcements"));
        announcementListModel = new DefaultListModel<String>();
        JList<String> annList = new JList<String>(announcementListModel);
        annList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        annPanel.add(new JScrollPane(annList), BorderLayout.CENTER);
        panel.add(annPanel);

        // Events Panel (Right)
        JPanel evPanel = new JPanel(new BorderLayout(5, 5));
        evPanel.setBorder(BorderFactory.createTitledBorder("Upcoming Alumni Events & Webinars"));
        String[] evCols = {"Event Title", "Date", "Venue / Mode"};
        eventsTableModel = new DefaultTableModel(evCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable evTable = new JTable(eventsTableModel);
        evTable.setRowHeight(24);
        evTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        evPanel.add(new JScrollPane(evTable), BorderLayout.CENTER);
        panel.add(evPanel);

        return panel;
    }

    // =========================================================================
    // 6. Admin Portal Tab
    // =========================================================================
    private JPanel createAdminPanel() {
        adminContainerPanel = new JPanel();
        adminCardLayout = new CardLayout();
        adminContainerPanel.setLayout(adminCardLayout);

        // Locked view
        JPanel lockedCard = new JPanel(new GridBagLayout());
        JLabel lockMsg = new JLabel("<html><center><h3>Administrator Privileges Required</h3>" +
                "<p>Please log in using an administrator account to access this panel.</p>" +
                "<p><i>Default credentials: admin / Admin@123</i></p></center></html>");
        lockedCard.add(lockMsg);
        adminContainerPanel.add(lockedCard, "LOCKED");

        // Unlocked Admin Management View
        JPanel unlockedCard = new JPanel(new BorderLayout(10, 10));
        unlockedCard.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top: Pending Registrations Table
        JPanel pendingPanel = new JPanel(new BorderLayout(5, 5));
        pendingPanel.setBorder(BorderFactory.createTitledBorder("Pending Alumni Registrations Awaiting Verification"));

        String[] pCols = {"Username", "Full Name", "Email", "Batch", "Department", "Role", "Company"};
        pendingTableModel = new DefaultTableModel(pCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        pendingTable = new JTable(pendingTableModel);
        pendingTable.setRowHeight(24);
        pendingPanel.add(new JScrollPane(pendingTable), BorderLayout.CENTER);

        JPanel pBtnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton approveBtn = new JButton("Approve Registration");
        approveBtn.setBackground(new Color(30, 130, 76));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setOpaque(true);
        approveBtn.addActionListener(e -> {
            int row = pendingTable.getSelectedRow();
            if (row != -1) {
                String u = (String) pendingTableModel.getValueAt(row, 0);
                service.verify(u);
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Alumnus @" + u + " has been approved and verified!", "Approved", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please select an alumnus from the pending table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });
        pBtnBar.add(approveBtn);

        JButton rejectBtn = new JButton("Reject & Delete");
        rejectBtn.setBackground(new Color(192, 57, 43));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setOpaque(true);
        rejectBtn.addActionListener(e -> {
            int row = pendingTable.getSelectedRow();
            if (row != -1) {
                String u = (String) pendingTableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to reject and remove registration for @" + u + "?", "Confirm Rejection", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    service.delete(u);
                    refreshAllData();
                }
            }
        });
        pBtnBar.add(rejectBtn);
        pendingPanel.add(pBtnBar, BorderLayout.SOUTH);

        unlockedCard.add(pendingPanel, BorderLayout.CENTER);

        // Bottom: Post announcement / add event forms
        JPanel bottomForms = new JPanel(new GridLayout(1, 2, 10, 10));

        // Form: Post Announcement
        JPanel postAnnPanel = new JPanel(new GridBagLayout());
        postAnnPanel.setBorder(BorderFactory.createTitledBorder("Post College Announcement"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; postAnnPanel.add(new JLabel("Title:"), g);
        g.gridx = 1; newAnnTitleField = new JTextField(15); postAnnPanel.add(newAnnTitleField, g);

        g.gridx = 0; g.gridy = 1; postAnnPanel.add(new JLabel("Content:"), g);
        g.gridx = 1; newAnnBodyArea = new JTextArea(3, 15);
        postAnnPanel.add(new JScrollPane(newAnnBodyArea), g);

        JButton pubAnnBtn = new JButton("Publish Announcement");
        pubAnnBtn.addActionListener(e -> {
            String title = newAnnTitleField.getText().trim();
            String body = newAnnBodyArea.getText().trim();
            if (title.isEmpty() || body.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please provide title and content.", "Incomplete", JOptionPane.WARNING_MESSAGE);
                return;
            }
            service.addAnnouncement(title, body);
            newAnnTitleField.setText("");
            newAnnBodyArea.setText("");
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Announcement published!", "Published", JOptionPane.INFORMATION_MESSAGE);
        });
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; postAnnPanel.add(pubAnnBtn, g);
        bottomForms.add(postAnnPanel);

        // Form: Add Event
        JPanel postEvPanel = new JPanel(new GridBagLayout());
        postEvPanel.setBorder(BorderFactory.createTitledBorder("Schedule Alumni Event / Meet"));
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 0; postEvPanel.add(new JLabel("Event:"), g);
        g.gridx = 1; newEventTitleField = new JTextField(15); postEvPanel.add(newEventTitleField, g);

        g.gridx = 0; g.gridy = 1; postEvPanel.add(new JLabel("Date:"), g);
        g.gridx = 1; newEventDateField = new JTextField(15);
        newEventDateField.setText("2026-12-25");
        postEvPanel.add(newEventDateField, g);

        g.gridx = 0; g.gridy = 2; postEvPanel.add(new JLabel("Venue:"), g);
        g.gridx = 1; newEventLocationField = new JTextField(15);
        newEventLocationField.setText("Campus Auditorium");
        postEvPanel.add(newEventLocationField, g);

        JButton addEvBtn = new JButton("Add Event");
        addEvBtn.addActionListener(e -> {
            String title = newEventTitleField.getText().trim();
            String date = newEventDateField.getText().trim();
            String loc = newEventLocationField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Event title is required.", "Incomplete", JOptionPane.WARNING_MESSAGE);
                return;
            }
            service.addEvent(title, date, loc);
            newEventTitleField.setText("");
            refreshAllData();
            JOptionPane.showMessageDialog(this, "Event added successfully!", "Added", JOptionPane.INFORMATION_MESSAGE);
        });
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; postEvPanel.add(addEvBtn, g);
        bottomForms.add(postEvPanel);

        unlockedCard.add(bottomForms, BorderLayout.SOUTH);
        adminContainerPanel.add(unlockedCard, "UNLOCKED");

        adminCardLayout.show(adminContainerPanel, "LOCKED");
        return adminContainerPanel;
    }

    // =========================================================================
    // Core Actions & Data Refresh
    // =========================================================================
    private void refreshAllData() {
        refreshDirectory();
        refreshBatchmates();
        refreshAnnouncementsAndEvents();
        refreshPendingList();
        updateUserUI();
    }

    private void refreshDirectory() {
        String keyword = searchField.getText().trim();
        String year = (String) yearFilterCombo.getSelectedItem();
        List<Alumni> list = service.search(keyword, year);

        directoryTableModel.setRowCount(0);
        for (Alumni a : list) {
            directoryTableModel.addRow(new Object[]{
                    a.getUsername(),
                    a.getName(),
                    a.getGraduationYear(),
                    a.getDepartment(),
                    a.getOccupation(),
                    a.getCompany(),
                    a.getEmail()
            });
        }
        statusLabel.setText("Showing " + list.size() + " verified alumni | Storage: XML Backend");
    }

    private void refreshBatchmates() {
        String yearStr = (String) batchmatesYearCombo.getSelectedItem();
        if (yearStr == null) return;
        try {
            int y = Integer.parseInt(yearStr);
            List<Alumni> list = service.getBatchmates(y);
            batchmatesTableModel.setRowCount(0);
            for (Alumni a : list) {
                batchmatesTableModel.addRow(new Object[]{
                        a.getName(),
                        a.getGraduationYear(),
                        a.getDepartment(),
                        a.getOccupation(),
                        a.getCompany(),
                        a.getEmail()
                });
            }
        } catch (NumberFormatException ignored) {}
    }

    private void refreshAnnouncementsAndEvents() {
        announcementListModel.clear();
        for (Announcement a : service.announcements()) {
            announcementListModel.addElement("[" + a.getDate() + "] " + a.getTitle() + " - " + a.getBody());
        }

        eventsTableModel.setRowCount(0);
        for (Event e : service.events()) {
            eventsTableModel.addRow(new Object[]{e.getTitle(), e.getDate(), e.getLocation()});
        }
    }

    private void refreshPendingList() {
        pendingTableModel.setRowCount(0);
        for (Alumni a : service.pending()) {
            pendingTableModel.addRow(new Object[]{
                    a.getUsername(),
                    a.getName(),
                    a.getEmail(),
                    a.getGraduationYear(),
                    a.getDepartment(),
                    a.getOccupation(),
                    a.getCompany()
            });
        }
    }

    private void performRegistration() {
        String username = regUsernameField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String year = regYearField.getText().trim();
        String dept = regDeptField.getText().trim();
        String occ = regOccupationField.getText().trim();
        String comp = regCompanyField.getText().trim();

        try {
            service.register(username, name, password, email, year, dept, occ, comp);
            clearRegistrationForm();
            refreshAllData();
            JOptionPane.showMessageDialog(this,
                    "<html><b>Registration Successful!</b><br><br>" +
                            "Your account @" + username + " has been submitted.<br>" +
                            "A college administrator will verify your profile before login is enabled.<br>" +
                            "You can switch to the 'Admin Portal' tab to approve it immediately.</html>",
                    "Registration Received", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidAlumniException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearRegistrationForm() {
        regUsernameField.setText("");
        regPasswordField.setText("");
        regNameField.setText("");
        regEmailField.setText("");
        regYearField.setText("");
        regDeptField.setText("");
        regOccupationField.setText("");
        regCompanyField.setText("");
    }

    private void performLogin() {
        String username = loginUsernameField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        try {
            Alumni user = service.login(username, password);
            currentLoggedInUser = user;
            updateUserUI();

            // Populate profile
            profileNameLabel.setText(user.getName());
            profileUsernameLabel.setText("@" + user.getUsername());
            profileEmailLabel.setText(user.getEmail());
            profileYearLabel.setText(String.valueOf(user.getGraduationYear()));
            profileDeptLabel.setText(user.getDepartment());
            profileOccupationField.setText(user.getOccupation());
            profileCompanyField.setText(user.getCompany());

            loginCardLayout.show(loginContainerPanel, "PROFILE");
            JOptionPane.showMessageDialog(this, "Welcome, " + user.getName() + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);

            if (user.isAdmin()) {
                adminCardLayout.show(adminContainerPanel, "UNLOCKED");
                tabbedPane.setSelectedIndex(5); // Switch to Admin tab
            }
        } catch (InvalidAlumniException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authentication Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performLogout() {
        currentLoggedInUser = null;
        updateUserUI();
        loginPasswordField.setText("");
        loginCardLayout.show(loginContainerPanel, "LOGIN");
        adminCardLayout.show(adminContainerPanel, "LOCKED");
        tabbedPane.setSelectedIndex(0);
        JOptionPane.showMessageDialog(this, "You have been logged out.", "Logout", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateUserUI() {
        if (currentLoggedInUser == null) {
            currentUserLabel.setText("Not logged in");
            logoutButton.setVisible(false);
            adminCardLayout.show(adminContainerPanel, "LOCKED");
        } else {
            String roleTag = currentLoggedInUser.isAdmin() ? " [Admin]" : " [Alumnus]";
            currentUserLabel.setText("Logged in: " + currentLoggedInUser.getName() + roleTag);
            logoutButton.setVisible(true);
            if (currentLoggedInUser.isAdmin()) {
                adminCardLayout.show(adminContainerPanel, "UNLOCKED");
            }
        }
    }
}
