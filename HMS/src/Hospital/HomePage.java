package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class HomePage extends JFrame implements ActionListener {

    String username, role;

    // Menu items
    JMenuItem addDoctorItem, viewDoctorsItem;
    JMenuItem admitPatientItem, viewPatientsItem, viewBedsItem;
    JMenuItem bookApptItem, viewApptsItem;
    JMenuItem erTriageItem;
    JMenuItem logoutItem, exitItem;

    // Dashboard buttons
    JButton btnDoctors, btnPatients, btnAppointments, btnEmergency, btnRefresh;

    // Live stat labels
    JLabel doctorCountLbl, patientCountLbl, bedCountLbl;

    // Auto-refresh timer
    javax.swing.Timer refreshTimer;

    public HomePage(String username, String role) {
        this.username = username;
        this.role = role;

        // Window Setup
        setTitle("Hospital Management System - Dashboard (" + role + ")");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(242, 246, 252));

        // 1. TOP MENU BAR
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(25, 55, 109));

        JMenu doctorMenu = createMenu("Doctors");
        addDoctorItem = createMenuItem("Add Doctor");
        viewDoctorsItem = createMenuItem("View Doctors");
        doctorMenu.add(addDoctorItem);
        doctorMenu.add(viewDoctorsItem);

        JMenu patientMenu = createMenu("Patients & Beds");
        admitPatientItem = createMenuItem("Admit Patient");
        viewPatientsItem = createMenuItem("View Patients");
        viewBedsItem = createMenuItem("Check Bed Availability");
        patientMenu.add(admitPatientItem);
        patientMenu.add(viewPatientsItem);
        patientMenu.add(viewBedsItem);

        JMenu apptMenu = createMenu("Appointments");
        bookApptItem = createMenuItem("Book Appointment");
        viewApptsItem = createMenuItem("View Appointments");
        apptMenu.add(bookApptItem);
        apptMenu.add(viewApptsItem);

        JMenu emergencyMenu = createMenu("Emergency (DSA)");
        erTriageItem = createMenuItem("ER Priority Triage Queue");
        emergencyMenu.add(erTriageItem);

        JMenu accountMenu = createMenu("Account");
        logoutItem = createMenuItem("Logout");
        exitItem = createMenuItem("Exit");
        accountMenu.add(logoutItem);
        accountMenu.add(exitItem);

        menuBar.add(doctorMenu);
        menuBar.add(patientMenu);
        menuBar.add(apptMenu);
        menuBar.add(emergencyMenu);
        menuBar.add(accountMenu);
        setJMenuBar(menuBar);

        // Role-based access restriction
        if (!role.equals("ADMIN")) {
            addDoctorItem.setEnabled(false);
        }

        // 2. HEADER BANNER
        JPanel headerPanel = new JPanel(null);
        headerPanel.setBounds(0, 0, 820, 75);
        headerPanel.setBackground(new Color(25, 55, 109));
        add(headerPanel);

        JLabel titleLbl = new JLabel("Hospital Management System");
        titleLbl.setBounds(25, 12, 420, 30);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(Color.WHITE);
        headerPanel.add(titleLbl);

        JLabel userInfoLbl = new JLabel("Logged in as: " + username + "  |  Role: " + role);
        userInfoLbl.setBounds(25, 44, 420, 20);
        userInfoLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userInfoLbl.setForeground(new Color(190, 215, 255));
        headerPanel.add(userInfoLbl);

        btnRefresh = new JButton("Refresh Stats");
        btnRefresh.setBounds(655, 22, 125, 32);
        btnRefresh.setBackground(new Color(46, 125, 50));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(this);
        headerPanel.add(btnRefresh);

        // 3. LIVE DATABASE SUMMARY CARDS
        doctorCountLbl = createStatCard("Total Doctors", "0", 30, 100, new Color(25, 118, 210));
        patientCountLbl = createStatCard("Admitted Patients", "0", 290, 100, new Color(0, 131, 143));
        bedCountLbl = createStatCard("Available Beds", "0", 550, 100, new Color(46, 125, 50));

        // 4. QUICK-ACCESS ACTION BUTTONS
        JLabel quickLbl = new JLabel("Quick Actions");
        quickLbl.setBounds(30, 235, 200, 25);
        quickLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        quickLbl.setForeground(new Color(40, 50, 70));
        add(quickLbl);

        btnDoctors = createActionButton("Manage Doctors", 30, 270, new Color(25, 118, 210));
        btnPatients = createActionButton("Admit / View Patients", 220, 270, new Color(0, 131, 143));
        btnAppointments = createActionButton("Appointments", 410, 270, new Color(106, 27, 154));
        btnEmergency = createActionButton("ER Triage (PriorityQueue)", 600, 270, new Color(198, 40, 40));

        // Load counts from PostgreSQL
        loadDashboardStats();

        refreshTimer = new javax.swing.Timer(4000, e -> loadDashboardStats());
        refreshTimer.start();

        setVisible(true);
    }

    // Helper to style top menus
    private JMenu createMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return menu;
    }

    // Helper to style dropdown items & attach listener
    private JMenuItem createMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.addActionListener(this);
        return item;
    }

    // Helper to draw a summary card and return its value label
    private JLabel createStatCard(String title, String initialVal, int x, int y, Color accent) {
        JPanel card = new JPanel(null);
        card.setBounds(x, y, 230, 110);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createMatteBorder(4, 0, 0, 0, accent));
        add(card);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setBounds(18, 15, 190, 22);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLbl.setForeground(Color.DARK_GRAY);
        card.add(titleLbl);

        JLabel valueLbl = new JLabel(initialVal);
        valueLbl.setBounds(18, 45, 190, 45);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLbl.setForeground(accent);
        card.add(valueLbl);

        return valueLbl;
    }

    // Helper to create quick-launch buttons
    private JButton createActionButton(String text, int x, int y, Color bg) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, 180, 50);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.addActionListener(this);
        add(btn);
        return btn;
    }

    // Fetches live counts from PostgreSQL
    public void loadDashboardStats() {
        try {
            ConnectionClass obj = new ConnectionClass();

            ResultSet rs1 = obj.stm.executeQuery("SELECT COUNT(*) FROM doctors");
            if (rs1.next())
                doctorCountLbl.setText(String.valueOf(rs1.getInt(1)));

            ResultSet rs2 = obj.stm.executeQuery("SELECT COUNT(*) FROM patients");
            if (rs2.next())
                patientCountLbl.setText(String.valueOf(rs2.getInt(1)));

            ResultSet rs3 = obj.stm.executeQuery("SELECT COUNT(*) FROM beds WHERE status = 'AVAILABLE'");
            if (rs3.next())
                bedCountLbl.setText(String.valueOf(rs3.getInt(1)));

            obj.con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();

        if (src == btnRefresh) {
            loadDashboardStats();
        } else if (src == logoutItem) {
            if (refreshTimer != null) refreshTimer.stop();
            this.dispose();
            new LoginPage();
        } else if (src == exitItem) {
            if (refreshTimer != null) refreshTimer.stop();
            System.exit(0);
        } else if (src == addDoctorItem) {
            new AddDoctor();
        } else if (src == viewDoctorsItem || src == btnDoctors) {
            new ViewDoctors();
        } else if (src == viewBedsItem) {
            new ViewBeds();
        } else if (src == admitPatientItem || src == btnPatients) {
            new AdmitPatient();
        } else if (src == viewPatientsItem) {
            new ViewPatients();
        } else if (src == bookApptItem) {
            new BookAppointment();
        } else if (src == viewApptsItem || src == btnAppointments) {
            new ViewAppointments();
        } else if (src == erTriageItem || src == btnEmergency) {
            new EmergencyTriage();
        }
    }
}