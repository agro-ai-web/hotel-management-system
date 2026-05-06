package com.hotel.departments;

import com.hotel.models.*;
import com.hotel.utils.DataManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HiringDepartment extends JPanel {
    private Applicant[] applicants = new Applicant[100];
    private Employee[] employees = new Employee[100];
    private int applicantCount = 0;
    private int employeeCount = 0;
    private int nextApplicantId = 1;
    private int nextEmployeeId = 1;

    private Runnable backToMain;

    public HiringDepartment(Runnable backToMain) {
        this.backToMain = backToMain;
        // Load data
        loadData();

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("HIRING DEPARTMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
                "Add New Applicant", "View All Applicants", "Interview Applicant",
                "Hire Applicant", "View All Employees", "Search Applicant", "Exit"
        };

        for (int i = 0; i < options.length; i++) {
            JButton btn = new JButton(options[i]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(250, 35));
            final int index = i + 1;
            btn.addActionListener(e -> handleAction(index));
            mainPanel.add(btn);
            mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        add(mainPanel);
    }

    private void loadData() {
        List<Employee> loadedEmployees = DataManager.loadEmployees();
        for (Employee e : loadedEmployees) {
            if (employeeCount < employees.length) {
                employees[employeeCount++] = e;
                if (e.getId() >= nextEmployeeId) {
                    nextEmployeeId = e.getId() + 1;
                }
            }
        }
    }

    private void saveData() {
        DataManager.saveEmployees(employees, employeeCount);
    }

    private void handleAction(int choice) {
        try {
            switch (choice) {
                case 1: addApplicant(); break;
                case 2: viewAllApplicants(); break;
                case 3: interviewApplicant(); break;
                case 4: hireApplicant(); break;
                case 5: viewAllEmployees(); break;
                case 6: searchApplicant(); break;
                case 7: backToMain.run(); break;
            }
            saveData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format entered!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addApplicant() {
        if (applicantCount >= applicants.length) {
            JOptionPane.showMessageDialog(this, "Applicant database is full!");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter applicant name:");
        if (name == null || name.isEmpty()) return;

        String position = JOptionPane.showInputDialog(this, "Enter position applying for:");
        String phone = JOptionPane.showInputDialog(this, "Enter phone number:");

        Applicant newApplicant = new Applicant(nextApplicantId++, name, position, phone);
        applicants[applicantCount++] = newApplicant;

        JOptionPane.showMessageDialog(this, "Applicant added successfully!\nApplicant ID: " + newApplicant.getId());
    }

    private void viewAllApplicants() {
        if (applicantCount == 0) {
            JOptionPane.showMessageDialog(this, "No applicants in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("Total Applicants: " + applicantCount + "\n\n");
        for (int i = 0; i < applicantCount; i++) {
            Applicant a = applicants[i];
            sb.append("ID: ").append(a.getId()).append(" | Name: ").append(a.getName())
              .append(" | Position: ").append(a.getPosition()).append(" | Status: ").append(a.getStatus()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Applicants", JOptionPane.INFORMATION_MESSAGE);
    }

    private void interviewApplicant() {
        String idStr = JOptionPane.showInputDialog(this, "Enter applicant ID to interview:");
        if (idStr == null) return;
        int id = Integer.parseInt(idStr);

        Applicant applicant = findApplicantById(id);
        if (applicant == null) {
            JOptionPane.showMessageDialog(this, "Applicant not found!");
            return;
        }

        if (!"Pending".equals(applicant.getStatus())) {
            JOptionPane.showMessageDialog(this, "This applicant has already been interviewed!");
            return;
        }

        String[] results = {"Pass (Ready to hire)", "Reject"};
        String result = (String) JOptionPane.showInputDialog(this, "Select interview result for " + applicant.getName() + ":",
                "Interview Result", JOptionPane.QUESTION_MESSAGE, null, results, results[0]);

        if (result != null) {
            if (result.startsWith("Pass")) {
                applicant.setStatus("Interviewed");
                JOptionPane.showMessageDialog(this, "Interview passed! Applicant is ready for hiring.");
            } else {
                applicant.setStatus("Rejected");
                JOptionPane.showMessageDialog(this, "Applicant has been rejected.");
            }
        }
    }

    private void hireApplicant() {
        if (employeeCount >= employees.length) {
            JOptionPane.showMessageDialog(this, "Employee database is full!");
            return;
        }

        String idStr = JOptionPane.showInputDialog(this, "Enter applicant ID to hire:");
        if (idStr == null) return;
        int id = Integer.parseInt(idStr);

        Applicant applicant = findApplicantById(id);
        if (applicant == null) {
            JOptionPane.showMessageDialog(this, "Applicant not found!");
            return;
        }

        if (!"Interviewed".equals(applicant.getStatus())) {
            JOptionPane.showMessageDialog(this, "This applicant must be interviewed first!");
            return;
        }

        String hireDate = JOptionPane.showInputDialog(this, "Enter hire date (DD/MM/YYYY):");
        if (hireDate == null) return;

        Employee newEmployee = new Employee(nextEmployeeId++, applicant.getName(), applicant.getPosition(), applicant.getPhoneNumber(), hireDate);
        employees[employeeCount++] = newEmployee;
        applicant.setStatus("Hired");

        JOptionPane.showMessageDialog(this, "Applicant hired successfully!\nEmployee ID: " + newEmployee.getId());
    }

    private void viewAllEmployees() {
        if (employeeCount == 0) {
            JOptionPane.showMessageDialog(this, "No employees in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("Total Employees: " + employeeCount + "\n\n");
        for (int i = 0; i < employeeCount; i++) {
            Employee e = employees[i];
            sb.append("ID: ").append(e.getId()).append(" | Name: ").append(e.getName())
              .append(" | Position: ").append(e.getPosition()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Employees", JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchApplicant() {
        String name = JOptionPane.showInputDialog(this, "Enter applicant name to search:");
        if (name == null || name.isEmpty()) return;
        name = name.toLowerCase();

        StringBuilder sb = new StringBuilder("Search Results:\n\n");
        boolean found = false;
        for (int i = 0; i < applicantCount; i++) {
            if (applicants[i].getName().toLowerCase().contains(name)) {
                Applicant a = applicants[i];
                sb.append("ID: ").append(a.getId()).append(" | Name: ").append(a.getName()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No applicants found.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Search Results", JOptionPane.INFORMATION_MESSAGE);
    }

    private Applicant findApplicantById(int id) {
        for (int i = 0; i < applicantCount; i++) {
            if (applicants[i].getId() == id) return applicants[i];
        }
        return null;
    }

    
}
