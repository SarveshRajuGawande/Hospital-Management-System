package Hospital;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.PriorityQueue;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EmergencyTriage extends JFrame implements ActionListener {

    // DSA Node implementing Comparable so PriorityQueue orders by severity first, then arrival order
    private static class EmergencyPatient implements Comparable<EmergencyPatient> {
        String name;
        String condition;
        int priority; // 1 = CRITICAL, 2 = URGENT, 3 = ROUTINE
        int arrivalOrder;

        EmergencyPatient(String name, String condition, int priority, int arrivalOrder) {
            this.name = name;
            this.condition = condition;
            this.priority = priority;
            this.arrivalOrder = arrivalOrder;
        }

        String getPriorityLabel() {
            if (priority == 1) return "1 - CRITICAL";
            if (priority == 2) return "2 - URGENT";
            return "3 - ROUTINE";
        }

        @Override
        public int compareTo(EmergencyPatient other) {
            if (this.priority != other.priority) {
                return Integer.compare(this.priority, other.priority);
            }
            return Integer.compare(this.arrivalOrder, other.arrivalOrder);
        }
    }

    PriorityQueue<EmergencyPatient> triageQueue = new PriorityQueue<>();
    int arrivalCounter = 1;

    JTextField nameField, conditionField;
    JComboBox<String> priorityBox;
    JButton addBtn, treatNextBtn, closeBtn;
    JTable queueTable;
    DefaultTableModel model;

    public EmergencyTriage() {
        setTitle("Hospital Management System - ER Triage (PriorityQueue)");
        setSize(820, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 248, 252));

        JLabel heading = new JLabel("Emergency Room Triage Queue (DSA)", SwingConstants.CENTER);
        heading.setBounds(170, 15, 480, 30);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 21));
        heading.setForeground(new Color(198, 40, 40));
        add(heading);

        // Input Panel
        JPanel formPanel = new JPanel(null);
        formPanel.setBounds(30, 58, 745, 65);
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Register Emergency Case"));
        add(formPanel);

        JLabel nameLbl = new JLabel("Name:");
        nameLbl.setBounds(15, 26, 45, 25);
        formPanel.add(nameLbl);

        nameField = new JTextField();
        nameField.setBounds(60, 26, 130, 26);
        formPanel.add(nameField);

        JLabel condLbl = new JLabel("Condition:");
        condLbl.setBounds(205, 26, 65, 25);
        formPanel.add(condLbl);

        conditionField = new JTextField();
        conditionField.setBounds(270, 26, 165, 26);
        formPanel.add(conditionField);

        JLabel prioLbl = new JLabel("Severity:");
        prioLbl.setBounds(448, 26, 55, 25);
        formPanel.add(prioLbl);

        String[] priorities = {"1 - CRITICAL", "2 - URGENT", "3 - ROUTINE"};
        priorityBox = new JComboBox<>(priorities);
        priorityBox.setBounds(505, 26, 120, 26);
        formPanel.add(priorityBox);

        addBtn = new JButton("Enqueue");
        addBtn.setBounds(638, 24, 92, 30);
        addBtn.setBackground(new Color(198, 40, 40));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(this);
        formPanel.add(addBtn);

        // Queue Table
        String[] columns = {"Queue #", "Arrival #", "Patient Name", "Condition", "Priority Level"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        queueTable = new JTable(model);
        queueTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueTable.setRowHeight(26);
        queueTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        queueTable.getTableHeader().setBackground(new Color(198, 40, 40));
        queueTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(queueTable);
        scrollPane.setBounds(30, 140, 745, 250);
        add(scrollPane);

        // Bottom Buttons
        treatNextBtn = new JButton("Treat Next Patient (Dequeue)");
        treatNextBtn.setBounds(215, 410, 230, 34);
        treatNextBtn.setBackground(new Color(46, 125, 50));
        treatNextBtn.setForeground(Color.WHITE);
        treatNextBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        treatNextBtn.setFocusPainted(false);
        treatNextBtn.addActionListener(this);
        add(treatNextBtn);

        closeBtn = new JButton("Close");
        closeBtn.setBounds(465, 410, 120, 34);
        closeBtn.setBackground(new Color(120, 130, 145));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(this);
        add(closeBtn);

        setVisible(true);
    }

    private void refreshQueueTable() {
        model.setRowCount(0);
        ArrayList<EmergencyPatient> sortedList = new ArrayList<>(triageQueue);
        Collections.sort(sortedList);

        int rank = 1;
        for (EmergencyPatient p : sortedList) {
            model.addRow(new Object[]{rank++, p.arrivalOrder, p.name, p.condition, p.getPriorityLabel()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();
        if (src == addBtn) {
            String name = nameField.getText().trim();
            String cond = conditionField.getText().trim();
            int priority = priorityBox.getSelectedIndex() + 1;

            if (name.isEmpty() || cond.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter both patient name and condition.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }

            triageQueue.offer(new EmergencyPatient(name, cond, priority, arrivalCounter++));
            nameField.setText("");
            conditionField.setText("");
            refreshQueueTable();

        } else if (src == treatNextBtn) {
            if (triageQueue.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No emergency patients waiting in queue!", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            EmergencyPatient next = triageQueue.poll();
            refreshQueueTable();
            JOptionPane.showMessageDialog(
                this,
                "Now treating:\n" + next.name + "\nCondition: " + next.condition + "\nPriority: " + next.getPriorityLabel(),
                "Patient Called",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else if (src == closeBtn) {
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new EmergencyTriage();
    }
}