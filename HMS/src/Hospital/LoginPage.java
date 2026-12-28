package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class LoginPage extends JFrame implements ActionListener {

    JLabel titleLabel, userLabel, passLabel, roleLabel;
    JTextField userField;
    JPasswordField passField;
    JComboBox<String> roleBox;
    JButton loginBtn, cancelBtn;

    public LoginPage() {
        setTitle("Hospital Management System - Login");
        setSize(460, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        titleLabel = new JLabel("HMS Portal Login", SwingConstants.CENTER);
        titleLabel.setBounds(80, 20, 300, 35);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(25, 55, 109));
        add(titleLabel);

        roleLabel = new JLabel("Role:");
        roleLabel.setBounds(60, 75, 100, 25);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        add(roleLabel);

        String[] roles = {"ADMIN", "DOCTOR", "RECEPTIONIST"};
        roleBox = new JComboBox<>(roles);
        roleBox.setBounds(170, 75, 210, 28);
        roleBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(roleBox);

        userLabel = new JLabel("Username:");
        userLabel.setBounds(60, 118, 100, 25);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        add(userLabel);

        userField = new JTextField();
        userField.setBounds(170, 118, 210, 28);
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(userField);

        passLabel = new JLabel("Password:");
        passLabel.setBounds(60, 160, 100, 25);
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        add(passLabel);

        passField = new JPasswordField();
        passField.setBounds(170, 160, 210, 28);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(passField);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(110, 215, 110, 34);
        loginBtn.setBackground(new Color(25, 118, 210));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(this);
        add(loginBtn);

        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(240, 215, 110, 34);
        cancelBtn.setBackground(new Color(211, 47, 47));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(this);
        add(cancelBtn);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == loginBtn) {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            String role = (String) roleBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                ConnectionClass obj = new ConnectionClass();
                String query = "SELECT * FROM login WHERE username = ? AND password = ? AND role = ?";
                PreparedStatement pst = obj.con.prepareStatement(query);
                pst.setString(1, username);
                pst.setString(2, password);
                pst.setString(3, role);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Welcome, " + username + " (" + role + ")!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                    this.dispose();
                    new HomePage(username, role);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username, password, or role.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    passField.setText("");
                }

                rs.close();
                pst.close();
                obj.con.close();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (ae.getSource() == cancelBtn) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}