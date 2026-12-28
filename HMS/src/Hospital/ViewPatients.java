package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ViewPatients extends JFrame implements ActionListener {

    JTextField searchField;
    JButton searchBtn, resetBtn, dischargeBtn, closeBtn;
    JTable patientTable;
    DefaultTableModel model;

    public ViewPatients() {
        setTitle("Hospital Management System - View Patients");
        setSize(940, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel("Admitted Patients", SwingConstants.CENTER);
        heading.setBounds(270, 15, 400, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        // Search Row
        JLabel searchLbl = new JLabel("Search (Name / Diagnosis):");
        searchLbl.setBounds(30, 62, 180, 26);
        searchLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(searchLbl);

        searchField = new JTextField();
        searchField.setBounds(210, 62, 260, 28);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(searchField);

        searchBtn = createButton("Search", 485, 62, 95, 28, new Color(25, 118, 210));
        resetBtn = createButton("Show All", 590, 62, 95, 28, new Color(100, 116, 139));

        // Table
        String[] columns = {"ID", "Patient Name", "Age", "Gender", "Phone", "Diagnosis", "Bed No.", "Assigned Doctor"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        patientTable = new JTable(model);
        patientTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        patientTable.setRowHeight(26);
        patientTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        patientTable.getTableHeader().setBackground(new Color(25, 55, 109));
        patientTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(patientTable);
        scrollPane.setBounds(30, 108, 865, 280);
        add(scrollPane);

        // Bottom buttons
        dischargeBtn = createButton("Discharge Selected", 300, 405, 165, 34, new Color(230, 81, 0));
        closeBtn = createButton("Close", 485, 405, 120, 34, new Color(211, 47, 47));

        loadPatients("");
        setVisible(true);
    }

    private JButton createButton(String text, int x, int y, int w, int h, Color bg) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, w, h);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.addActionListener(this);
        add(btn);
        return btn;
    }

    public void loadPatients(String keyword) {
        model.setRowCount(0);
        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "SELECT p.patient_id, p.name, p.age, p.gender, p.phone, p.diagnosis, " +
                         "COALESCE(b.bed_number, 'Unassigned') AS bed_no, " +
                         "COALESCE(d.name, 'Unassigned') AS doctor_name " +
                         "FROM patients p " +
                         "LEFT JOIN beds b ON p.bed_id = b.bed_id " +
                         "LEFT JOIN doctors d ON p.doctor_id = d.doctor_id ";

            PreparedStatement pst;
            if (keyword.isEmpty()) {
                sql += "ORDER BY p.patient_id ASC";
                pst = obj.con.prepareStatement(sql);
            } else {
                sql += "WHERE p.name ILIKE ? OR p.diagnosis ILIKE ? ORDER BY p.patient_id ASC";
                pst = obj.con.prepareStatement(sql);
                String pattern = "%" + keyword + "%";
                pst.setString(1, pattern);
                pst.setString(2, pattern);
            }

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("patient_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("diagnosis"),
                    rs.getString("bed_no"),
                    rs.getString("doctor_name")
                });
            }

            rs.close();
            pst.close();
            obj.con.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void dischargeSelectedPatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int patientId = (int) model.getValueAt(selectedRow, 0);
        String patientName = (String) model.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Discharge " + patientName + " (ID: " + patientId + ") and free their bed?",
            "Confirm Discharge",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        ConnectionClass obj = null;
        try {
            obj = new ConnectionClass();
            obj.con.setAutoCommit(false);

            // 1. Find the patient's bed_id
            Integer bedId = null;
            PreparedStatement pstFind = obj.con.prepareStatement("SELECT bed_id FROM patients WHERE patient_id = ?");
            pstFind.setInt(1, patientId);
            ResultSet rs = pstFind.executeQuery();
            if (rs.next()) {
                int b = rs.getInt("bed_id");
                if (!rs.wasNull()) bedId = b;
            }
            rs.close();
            pstFind.close();

            // 2. Delete the patient record
            PreparedStatement pstDel = obj.con.prepareStatement("DELETE FROM patients WHERE patient_id = ?");
            pstDel.setInt(1, patientId);
            pstDel.executeUpdate();
            pstDel.close();

            // 3. Free the bed if one was assigned
            if (bedId != null) {
                PreparedStatement pstFree = obj.con.prepareStatement("UPDATE beds SET status = 'AVAILABLE' WHERE bed_id = ?");
                pstFree.setInt(1, bedId);
                pstFree.executeUpdate();
                pstFree.close();
            }

            obj.con.commit();
            JOptionPane.showMessageDialog(this, patientName + " discharged successfully! Bed is now AVAILABLE.");
            loadPatients("");
        } catch (SQLException ex) {
            try {
                if (obj != null && obj.con != null) obj.con.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (obj != null && obj.con != null) {
                    obj.con.setAutoCommit(true);
                    obj.con.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();
        if (src == searchBtn) {
            loadPatients(searchField.getText().trim());
        } else if (src == resetBtn) {
            searchField.setText("");
            loadPatients("");
        } else if (src == dischargeBtn) {
            dischargeSelectedPatient();
        } else if (src == closeBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new ViewPatients();
    }
}