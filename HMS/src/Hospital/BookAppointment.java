package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;

public class BookAppointment extends JFrame implements ActionListener {

    private static class ComboItem {
        int id;
        String label;

        ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    JComboBox<ComboItem> patientBox, doctorBox;
    JTextField dateField;
    JComboBox<String> slotBox;
    JButton bookBtn, cancelBtn;

    public BookAppointment() {
        setTitle("Hospital Management System - Book Appointment");
        setSize(500, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel("Book Appointment", SwingConstants.CENTER);
        heading.setBounds(100, 18, 300, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        addLabel("Select Patient:", 50, 75);
        patientBox = new JComboBox<>();
        patientBox.setBounds(185, 75, 250, 28);
        patientBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(patientBox);

        addLabel("Select Doctor:", 50, 120);
        doctorBox = new JComboBox<>();
        doctorBox.setBounds(185, 120, 250, 28);
        doctorBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(doctorBox);

        addLabel("Date (YYYY-MM-DD):", 50, 165);
        dateField = new JTextField(LocalDate.now().toString());
        dateField.setBounds(185, 165, 250, 28);
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(dateField);

        addLabel("Time Slot:", 50, 210);
        String[] slots = {"09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM"};
        slotBox = new JComboBox<>(slots);
        slotBox.setBounds(185, 210, 250, 28);
        slotBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(slotBox);

        bookBtn = new JButton("Book Appointment");
        bookBtn.setBounds(100, 265, 155, 34);
        bookBtn.setBackground(new Color(106, 27, 154));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookBtn.setFocusPainted(false);
        bookBtn.addActionListener(this);
        add(bookBtn);

        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(275, 265, 120, 34);
        cancelBtn.setBackground(new Color(120, 130, 145));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(this);
        add(cancelBtn);

        loadDropdowns();
        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 135, 26);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(lbl);
    }

    private void loadDropdowns() {
        try {
            ConnectionClass obj = new ConnectionClass();

            PreparedStatement pstP = obj.con.prepareStatement("SELECT patient_id, name FROM patients ORDER BY patient_id ASC");
            ResultSet rsP = pstP.executeQuery();
            while (rsP.next()) {
                patientBox.addItem(new ComboItem(rsP.getInt("patient_id"), rsP.getInt("patient_id") + " - " + rsP.getString("name")));
            }
            rsP.close();
            pstP.close();

            PreparedStatement pstD = obj.con.prepareStatement("SELECT doctor_id, name, specialization FROM doctors WHERE availability = 'AVAILABLE' ORDER BY doctor_id ASC");
            ResultSet rsD = pstD.executeQuery();
            while (rsD.next()) {
                doctorBox.addItem(new ComboItem(rsD.getInt("doctor_id"), rsD.getString("name") + " (" + rsD.getString("specialization") + ")"));
            }
            rsD.close();
            pstD.close();

            obj.con.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bookAppointment() {
        ComboItem patient = (ComboItem) patientBox.getSelectedItem();
        ComboItem doctor = (ComboItem) doctorBox.getSelectedItem();
        String dateText = dateField.getText().trim();
        String slot = (String) slotBox.getSelectedItem();

        if (patient == null || doctor == null) {
            JOptionPane.showMessageDialog(this, "Please make sure at least one patient and one available doctor exist.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date sqlDate;
        try {
            sqlDate = Date.valueOf(dateText);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD (e.g., 2026-12-28).", "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, time_slot, status) VALUES (?, ?, ?, ?, 'SCHEDULED')";
            PreparedStatement pst = obj.con.prepareStatement(sql);
            pst.setInt(1, patient.id);
            pst.setInt(2, doctor.id);
            pst.setDate(3, sqlDate);
            pst.setString(4, slot);

            if (pst.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Appointment booked for " + patient.label + " with " + doctor.label + " on " + dateText + " at " + slot + "!");
            }

            pst.close();
            obj.con.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == bookBtn) {
            bookAppointment();
        } else if (ae.getSource() == cancelBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new BookAppointment();
    }
}