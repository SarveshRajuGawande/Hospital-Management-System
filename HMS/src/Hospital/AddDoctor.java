package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class AddDoctor extends JFrame implements ActionListener {

    JTextField nameField, specField, phoneField, feeField;
    JComboBox<String> availBox;
    JButton saveBtn, cancelBtn;

    public AddDoctor() {
        setTitle("Add New Doctor");
        setSize(450, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Closes only this window
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel("Register New Doctor", SwingConstants.CENTER);
        heading.setBounds(75, 15, 300, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        // Name
        addLabel("Doctor Name:", 45, 65);
        nameField = addTextField(175, 65);

        // Specialization
        addLabel("Specialization:", 45, 110);
        specField = addTextField(175, 110);

        // Phone
        addLabel("Phone Number:", 45, 155);
        phoneField = addTextField(175, 155);

        // Consultation Fee
        addLabel("Consult Fee (₹):", 45, 200);
        feeField = addTextField(175, 200);

        // Availability
        addLabel("Availability:", 45, 245);
        String[] statuses = {"AVAILABLE", "ON_LEAVE"};
        availBox = new JComboBox<>(statuses);
        availBox.setBounds(175, 245, 210, 28);
        availBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(availBox);

        // Buttons
        saveBtn = new JButton("Save Doctor");
        saveBtn.setBounds(95, 295, 120, 34);
        saveBtn.setBackground(new Color(25, 118, 210));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(this);
        add(saveBtn);

        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(235, 295, 110, 34);
        cancelBtn.setBackground(new Color(120, 120, 120));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(this);
        add(cancelBtn);

        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 125, 25);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(lbl);
    }

    private JTextField addTextField(int x, int y) {
        JTextField tf = new JTextField();
        tf.setBounds(x, y, 210, 28);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(tf);
        return tf;
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == saveBtn) {
            String name = nameField.getText().trim();
            String spec = specField.getText().trim();
            String phone = phoneField.getText().trim();
            String feeText = feeField.getText().trim();
            String avail = (String) availBox.getSelectedItem();

            if (name.isEmpty() || spec.isEmpty() || phone.isEmpty() || feeText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double fee;
            try {
                fee = Double.parseDouble(feeText);
                if (fee < 0) throw new NumberFormatException();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Enter a valid positive number for Consultation Fee.", "Invalid Fee", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                ConnectionClass obj = new ConnectionClass();
                String sql = "INSERT INTO doctors (name, specialization, phone, consultation_fee, availability) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pst = obj.con.prepareStatement(sql);
                pst.setString(1, name);
                pst.setString(2, spec);
                pst.setString(3, phone);
                pst.setDouble(4, fee);
                pst.setString(5, avail);

                int rows = pst.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Doctor added successfully!");
                    this.dispose();
                }

                pst.close();
                obj.con.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (ae.getSource() == cancelBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new AddDoctor();
    }
}