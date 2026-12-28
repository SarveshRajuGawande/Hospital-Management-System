package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ViewAppointments extends JFrame implements ActionListener {

    JButton completeBtn, cancelApptBtn, refreshBtn, closeBtn;
    JTable apptTable;
    DefaultTableModel model;

    public ViewAppointments() {
        setTitle("Hospital Management System - View Appointments");
        setSize(860, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel("Scheduled Appointments", SwingConstants.CENTER);
        heading.setBounds(230, 15, 400, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        String[] columns = {"Appt ID", "Patient Name", "Doctor Name", "Date", "Time Slot", "Status"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        apptTable = new JTable(model);
        apptTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        apptTable.setRowHeight(26);
        apptTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        apptTable.getTableHeader().setBackground(new Color(25, 55, 109));
        apptTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(apptTable);
        scrollPane.setBounds(30, 65, 785, 310);
        add(scrollPane);

        completeBtn = createButton("Mark Completed", 170, 395, 140, 34, new Color(46, 125, 50));
        cancelApptBtn = createButton("Cancel Appt", 325, 395, 125, 34, new Color(230, 81, 0));
        refreshBtn = createButton("Refresh", 465, 395, 105, 34, new Color(25, 118, 210));
        closeBtn = createButton("Close", 585, 395, 105, 34, new Color(211, 47, 47));

        loadAppointments();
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

    public void loadAppointments() {
        model.setRowCount(0);
        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "SELECT a.appointment_id, p.name AS patient_name, d.name AS doctor_name, " +
                         "a.appointment_date, a.time_slot, a.status " +
                         "FROM appointments a " +
                         "JOIN patients p ON a.patient_id = p.patient_id " +
                         "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                         "ORDER BY a.appointment_date ASC, a.appointment_id ASC";
            PreparedStatement pst = obj.con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("appointment_id"),
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getDate("appointment_date"),
                    rs.getString("time_slot"),
                    rs.getString("status")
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

    private void updateStatus(String newStatus) {
        int selectedRow = apptTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int apptId = (int) model.getValueAt(selectedRow, 0);
        try {
            ConnectionClass obj = new ConnectionClass();
            PreparedStatement pst = obj.con.prepareStatement("UPDATE appointments SET status = ? WHERE appointment_id = ?");
            pst.setString(1, newStatus);
            pst.setInt(2, apptId);
            pst.executeUpdate();
            pst.close();
            obj.con.close();

            loadAppointments();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();
        if (src == completeBtn) {
            updateStatus("COMPLETED");
        } else if (src == cancelApptBtn) {
            updateStatus("CANCELLED");
        } else if (src == refreshBtn) {
            loadAppointments();
        } else if (src == closeBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new ViewAppointments();
    }
}