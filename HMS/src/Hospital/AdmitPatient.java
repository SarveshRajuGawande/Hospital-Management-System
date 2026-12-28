package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class AdmitPatient extends JFrame implements ActionListener {

    // Reusable helper class to store ID + display label for dropdowns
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

    JTextField nameField, ageField, phoneField, diagnosisField;
    JComboBox<String> genderBox;
    JComboBox<ComboItem> bedBox, doctorBox;
    JButton admitBtn, cancelBtn;

    public AdmitPatient() {
        setTitle("Hospital Management System - Admit Patient");
        setSize(520, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        // Heading
        JLabel heading = new JLabel("Admit New Patient", SwingConstants.CENTER);
        heading.setBounds(110, 18, 300, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        // Form Fields
        addLabel("Patient Name:", 55, 70);
        nameField = addTextField(185, 70);

        addLabel("Age:", 55, 112);
        ageField = addTextField(185, 112);

        addLabel("Gender:", 55, 154);
        String[] genders = {"Male", "Female", "Other"};
        genderBox = new JComboBox<>(genders);
        genderBox.setBounds(185, 154, 260, 28);
        genderBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(genderBox);

        addLabel("Phone Number:", 55, 196);
        phoneField = addTextField(185, 196);

        addLabel("Diagnosis:", 55, 238);
        diagnosisField = addTextField(185, 238);

        addLabel("Assign Bed:", 55, 280);
        bedBox = new JComboBox<>();
        bedBox.setBounds(185, 280, 260, 28);
        bedBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(bedBox);

        // Assign Doctor Dropdown
        addLabel("Assign Doctor:", 55, 322);
        doctorBox = new JComboBox<>();
        doctorBox.setBounds(185, 322, 260, 28);
        doctorBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(doctorBox);

        // Buttons
        admitBtn = new JButton("Admit Patient");
        admitBtn.setBounds(125, 382, 130, 34);
        admitBtn.setBackground(new Color(0, 131, 143));
        admitBtn.setForeground(Color.WHITE);
        admitBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        admitBtn.setFocusPainted(false);
        admitBtn.addActionListener(this);
        add(admitBtn);

        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(275, 382, 115, 34);
        cancelBtn.setBackground(new Color(120, 130, 145));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(this);
        add(cancelBtn);

        // Load available beds and doctors into dropdowns
        loadAvailableBeds();
        loadAvailableDoctors();

        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 120, 26);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(lbl);
    }

    private JTextField addTextField(int x, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(x, y, 260, 28);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(tf);
        return tf;
    }

    private void loadAvailableBeds() {
        bedBox.removeAllItems();
        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "SELECT bed_id, bed_number, ward_type, daily_rate FROM beds " +
                         "WHERE status = 'AVAILABLE' ORDER BY bed_id ASC";
            PreparedStatement pst = obj.con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("bed_id");
                String label = rs.getString("bed_number") + " (" + rs.getString("ward_type") + " - ₹" + rs.getDouble("daily_rate") + ")";
                bedBox.addItem(new ComboItem(id, label));
            }

            rs.close();
            pst.close();
            obj.con.close();

            if (bedBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "No available beds found! Add a bed in View Beds first.", "No Beds", JOptionPane.WARNING_MESSAGE);
                admitBtn.setEnabled(false);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error (Beds): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAvailableDoctors() {
        doctorBox.removeAllItems();
        try {
            ConnectionClass obj = new ConnectionClass();
            String sql = "SELECT doctor_id, name, specialization FROM doctors " +
                         "WHERE availability = 'AVAILABLE' ORDER BY doctor_id ASC";
            PreparedStatement pst = obj.con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("doctor_id");
                String label = rs.getString("name") + " (" + rs.getString("specialization") + ")";
                doctorBox.addItem(new ComboItem(id, label));
            }

            rs.close();
            pst.close();
            obj.con.close();

            if (doctorBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "No available doctors found! Add a doctor in Add Doctor first.", "No Doctors", JOptionPane.WARNING_MESSAGE);
                admitBtn.setEnabled(false);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error (Doctors): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void admitPatient() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String diagnosis = diagnosisField.getText().trim();
        ComboItem selectedBed = (ComboItem) bedBox.getSelectedItem();
        ComboItem selectedDoctor = (ComboItem) doctorBox.getSelectedItem();

        if (name.isEmpty() || ageText.isEmpty() || phone.isEmpty() || diagnosis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all patient details.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedBed == null || selectedDoctor == null) {
            JOptionPane.showMessageDialog(this, "Please select both an available bed and an available doctor.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0 || age >= 130) {
                JOptionPane.showMessageDialog(this, "Please enter a valid age (1 - 129).", "Invalid Age", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a whole number.", "Invalid Age", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ConnectionClass obj = null;
        try {
            obj = new ConnectionClass();
            obj.con.setAutoCommit(false);

            // 1. Insert patient with both bed_id and doctor_id
            String insertSql = "INSERT INTO patients (name, age, gender, phone, diagnosis, bed_id, doctor_id) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstInsert = obj.con.prepareStatement(insertSql);
            pstInsert.setString(1, name);
            pstInsert.setInt(2, age);
            pstInsert.setString(3, gender);
            pstInsert.setString(4, phone);
            pstInsert.setString(5, diagnosis);
            pstInsert.setInt(6, selectedBed.id);
            pstInsert.setInt(7, selectedDoctor.id);
            pstInsert.executeUpdate();
            pstInsert.close();

            // 2. Mark the assigned bed as OCCUPIED
            String updateSql = "UPDATE beds SET status = 'OCCUPIED' WHERE bed_id = ?";
            PreparedStatement pstUpdate = obj.con.prepareStatement(updateSql);
            pstUpdate.setInt(1, selectedBed.id);
            pstUpdate.executeUpdate();
            pstUpdate.close();

            obj.con.commit();

            JOptionPane.showMessageDialog(
                this,
                name + " admitted!\nBed: " + selectedBed.label + "\nDoctor: " + selectedDoctor.label,
                "Admission Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

            nameField.setText("");
            ageField.setText("");
            phoneField.setText("");
            diagnosisField.setText("");
            loadAvailableBeds();
            loadAvailableDoctors();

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
        if (ae.getSource() == admitBtn) {
            admitPatient();
        } else if (ae.getSource() == cancelBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new AdmitPatient();
    }
}