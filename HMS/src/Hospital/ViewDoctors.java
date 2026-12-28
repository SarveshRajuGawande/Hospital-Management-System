package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ViewDoctors extends JFrame implements ActionListener {
    JTextField searchField;
    JButton searchBtn, resetBtn, addBtn, closeBtn;
    JTable doctorTable;
    DefaultTableModel model;

    public ViewDoctors() {
        // WINDOW
        setTitle("Hospital Management System - View Doctors");
        setSize(820, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        // HEADING
        JLabel heading = new JLabel("Registered Doctors", SwingConstants.CENTER);
        heading.setBounds(210, 15, 400, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(25, 55, 109));
        add(heading);

        // SEARCH BAR
        JLabel searchLbl = new JLabel("Search (Name / Specialization):");
        searchLbl.setBounds(30, 62, 200, 26);
        searchLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(searchLbl);

        searchField = new JTextField();
        searchField.setBounds(230, 62, 240, 28);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        add(searchField);

        searchBtn = createButton("Search", 485, 62, 95, 28, new Color(25, 118, 210));
        resetBtn = createButton("Show All", 590, 62, 95, 28, new Color(100, 116, 139));
        addBtn = createButton("+ Add", 695, 62, 85, 28, new Color(46, 125, 50));

        // TBALE MODEL and JTABLE
        String[] columns = { "ID", "Doctor Name", "Specialization", "Phone", "Fee (₹)", "Availability" };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        doctorTable = new JTable(model);
        doctorTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        doctorTable.setRowHeight(26);
        doctorTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        doctorTable.getTableHeader().setBackground(new Color(25, 55, 109));
        doctorTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(doctorTable);
        scrollPane.setBounds(20, 108, 750, 270);
        add(scrollPane);

        closeBtn = createButton("Close", 355, 395, 110, 32, new Color(211, 47, 47));

        loadDoctors("");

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

    // INFO FROM PostgreSQL/DATABASE
    public void loadDoctors(String keyword) {
        model.setRowCount(0);
        try {
            ConnectionClass obj = new ConnectionClass();
            String sql;
            PreparedStatement pst;
            if (keyword.isEmpty()) {
                sql = "SELECT doctor_id, name, specialization, phone, consultation_fee, availability " +
                        "FROM doctors ORDER BY doctor_id ASC";
                pst = obj.con.prepareStatement(sql);
            } else {
                sql = "SELECT doctor_id, name, specialization, phone, consultation_fee, availability " +
                        "FROM doctors WHERE name ILIKE ? OR specialization ILIKE ? ORDER BY doctor_id ASC";
                pst = obj.con.prepareStatement(sql);
                String pattern = "%" + keyword + "%";
                pst.setString(1, pattern);
                pst.setString(2, pattern);
            }

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("doctor_id"),
                        rs.getString("name"),
                        rs.getString("specialization"),
                        rs.getString("phone"),
                        rs.getDouble("consultation_fee"),
                        rs.getString("availability")
                });
            }

            rs.close();
            pst.close();
            obj.con.close();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    @Override
    public void actionPerformed(ActionEvent ae)
    {
        Object src = ae.getSource();
        if(src == searchBtn)
        {
            loadDoctors(searchField.getText().trim());
        }
        else if (src == resetBtn) 
        {
            searchField.setText("");
            loadDoctors("");
        } 
        else if (src == addBtn) 
        {
            new AddDoctor();
        } 
        else if (src == closeBtn) 
        {
            this.dispose();
        }
    }
    public static void main(String[] args)
    {
        new ViewDoctors();
    }
}

