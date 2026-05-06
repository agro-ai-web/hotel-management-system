package com.hotel.departments;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class SalesMarketingDepartment extends JPanel {
    private Runnable backToMain;
    private ArrayList<String> assignedTasks;

    public SalesMarketingDepartment(Runnable backToMain) {
        this.backToMain = backToMain;
        this.assignedTasks = new ArrayList<>();
        setBackground(Color.WHITE);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("SALES & MARKETING");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
            "View Social Media Audience Reach",
            "Assign Video Task to Mobilography",
            "View Assigned Tasks",
            "Exit"
        };

        for (int i = 0; i < options.length; i++) {
            JButton btn = new JButton(options[i]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(300, 35));
            btn.setFont(new Font("Arial", Font.PLAIN, 14));
            final int index = i + 1;
            btn.addActionListener(e -> handleAction(index));
            add(btn);
            add(Box.createRigidArea(new Dimension(0, 5)));
        }
    }

    private void handleAction(int choice) {
        switch (choice) {
            case 1:
                String stats = "Social Media Audience Reach (Last 30 Days):\n\n" +
                               "Instagram: 125,400 reached\n" +
                               "TikTok: 350,000 reached\n" +
                               "Facebook: 45,200 reached\n" +
                               "X (Twitter): 12,000 reached";
                JOptionPane.showMessageDialog(this, stats, "Audience Reach", JOptionPane.INFORMATION_MESSAGE);
                break;
            case 2:
                String task = JOptionPane.showInputDialog(this, "Enter task description for Mobilography Team:");
                if (task != null && !task.trim().isEmpty()) {
                    assignedTasks.add(task);
                    JOptionPane.showMessageDialog(this, "Task assigned successfully to Mobilography Team:\n'" + task + "'", "Task Assigned", JOptionPane.INFORMATION_MESSAGE);
                }
                break;
            case 3:
                if (assignedTasks.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No tasks have been assigned yet.");
                } else {
                    StringBuilder sb = new StringBuilder("Assigned Tasks for Workers:\n\n");
                    for (int i = 0; i < assignedTasks.size(); i++) {
                        sb.append(i + 1).append(". ").append(assignedTasks.get(i)).append("\n");
                    }
                    JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Assigned Tasks", JOptionPane.INFORMATION_MESSAGE);
                }
                break;
            case 4:
                backToMain.run();
                break;
        }
    }
}
