package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ViewBeds extends JFrame implements ActionListener {
    JTextField bedNoField, rateField;
    JComboBox<String> wardBox;
    JButton addBedBtn, refreshBtn, closeBtn;

    JTable bedTable;
    DefaultTableModel model;

    public ViewBeds() {
        setTitle("Hospital Management System - Bed Management");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        // HEADING
        JLabel heading = new JLabel("Hospital Beds & Availbility", SwingConstants.CENTER);
        heading.setBounds(190, 15, 420, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        // ADD BED
        JPanel addPanel = new JPanel(null);
        addPanel.setBounds(30, 58, 725, 62);
        addPanel.setBackground(Color.WHITE);
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New Bed"));
        add(addPanel);

        JLabel bedNoLbl = new JLabel("Bed No:");
        bedNoLbl.setBounds(15, 24, 55, 25);
        bedNoLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addPanel.add(bedNoLbl);

        bedNoField = new JTextField();
        bedNoField.setBounds(70, 24, 105, 25);
        bedNoField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addPanel.add(bedNoField);

        JLabel wardLbl = new JLabel("Ward:");
        wardLbl.setBounds(190, 24, 45, 25);
        wardLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addPanel.add(wardLbl);

        String[] wards = {
            "GENERAL","ICU","PRIVATE"
        };
        wardBox = new JComboBox<>(wards);
        wardBox.setBounds(235, 24, 115, 26);
        wardBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addPanel.add(wardBox);

        JLabel rateLbl = new JLabel("Rate (₹):");
        rateLbl.setBounds(365, 24, 60, 25);
        rateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addPanel.add(rateLbl);

        rateField = new JTextField();
        rateField.setBounds(425, 24, 100, 26);
        rateField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addPanel.add(rateField);

        addBedBtn = new JButton("+ Add Bed");
        addBedBtn.setBounds(540, 22, 100, 30);
        addBedBtn.setBackground(new Color(46, 125, 50));
        addBedBtn.setForeground(Color.WHITE);
        addBedBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBedBtn.setFocusPainted(false);
        addBedBtn.addActionListener(this);
        addPanel.add(addBedBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(648, 22, 68, 30);
        refreshBtn.setBackground(new Color(25, 118, 210));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(this);
        addPanel.add(refreshBtn);

        // BED TABLE
        String[] columns = {
                "Bed ID",
                "Bed Number",
                "Ward Type",
                "Daily Rate (₹)",
                "Status"
        };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bedTable = new JTable(model);
        bedTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bedTable.setRowHeight(26);
        bedTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        bedTable.getTableHeader().setBackground(new Color(25, 55, 109));
        bedTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(bedTable);
        scrollPane.setBounds(30, 138, 725, 255);

        add(scrollPane);

        // Close button
        closeBtn = new JButton("Close");
        closeBtn.setBounds(340, 410, 110, 32);
        closeBtn.setBackground(new Color(211, 47, 47));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(this);
        add(closeBtn);

        loadBeds();
        setVisible(true);
    }

    public void loadBeds() {
        model.setRowCount(0);
        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "SELECT bed_id, bed_number, ward_type, daily_rate, status FROM beds ORDER BY bed_id ASC";
            PreparedStatement pst = obj.con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("bed_id"),
                        rs.getString("bed_number"),
                        rs.getString("ward_type"),
                        rs.getDouble("daily_rate"),
                        rs.getString("status")
                });
            }
            rs.close();
            pst.close();
            obj.con.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void addNewBed() {
        String bedNo = bedNoField.getText().trim().toUpperCase();
        String ward = (String) wardBox.getSelectedItem();
        String rateText = rateField.getText().trim();

        if (bedNo.isEmpty() || rateText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Bed Number and Daily Rate.", "Missing Fields",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double rate;
        try {
            rate = Double.parseDouble(rateText);
            if (rate < 0) {
                JOptionPane.showMessageDialog(this, "Daily rate cannot be negative.", "Invalid Rate",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Daily Rate.", "Invalid Rate",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "INSERT INTO beds (bed_number, ward_type, daily_rate, status) VALUES (?, ?, ?, 'AVAILABLE')";
            PreparedStatement pst = obj.con.prepareStatement(sql);
            pst.setString(1, bedNo);
            pst.setString(2, ward);
            pst.setDouble(3, rate);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Bed " + bedNo + " added successfully!");
                bedNoField.setText("");
                rateField.setText("");
                loadBeds();
            }

            pst.close();
            obj.con.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();

        if (src == addBedBtn) {
            addNewBed();
        } else if (src == refreshBtn) {
            loadBeds();
        } else if (src == closeBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new ViewBeds();
    }
}