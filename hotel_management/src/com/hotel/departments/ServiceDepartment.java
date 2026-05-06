package com.hotel.departments;

import com.hotel.models.*;
import javax.swing.*;
import java.awt.*;

public class ServiceDepartment extends JPanel {
    private ServiceRequest[] requests = new ServiceRequest[100];
    private ServiceStaff[] staff = new ServiceStaff[50];
    private int requestCount = 0;
    private int staffCount = 0;
    private int nextRequestId = 1;
    private int nextStaffId = 1;

    private Runnable backToMain;

    public ServiceDepartment(Runnable backToMain) {
        this.backToMain = backToMain;
        setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("SERVICE DEPARTMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
            "Add Service Request", "View All Requests", "Assign Staff to Request",
            "Update Request Status", "Complete Request", "Add Staff Member",
            "View All Staff", "View Pending Requests", "Exit"
        };

        for (int i = 0; i < options.length; i++) {
            JButton btn = new JButton(options[i]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(250, 35));
            btn.setFont(new Font("Arial", Font.PLAIN, 14));
            final int index = i + 1;
            btn.addActionListener(e -> handleAction(index));
            mainPanel.add(btn);
            mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        add(mainPanel);
    }

    private void handleAction(int choice) {
        try {
            switch (choice) {
                case 1: addServiceRequest(); break;
                case 2: viewAllRequests(); break;
                case 3: assignStaffToRequest(); break;
                case 4: updateRequestStatus(); break;
                case 5: completeRequest(); break;
                case 6: addStaff(); break;
                case 7: viewAllStaff(); break;
                case 8: viewPendingRequests(); break;
                case 9: backToMain.run(); break;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format entered!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addServiceRequest() {
        if (requestCount >= requests.length) {
            JOptionPane.showMessageDialog(this, "Request database is full!");
            return;
        }

        String roomStr = JOptionPane.showInputDialog(this, "Enter room number:");
        if (roomStr == null || roomStr.isEmpty()) return;
        int roomNumber = Integer.parseInt(roomStr);

        String[] types = {"Cleaning", "Personal Assistance", "Maintenance", "Laundry"};
        String serviceType = (String) JOptionPane.showInputDialog(this, "Select service type:", "Service Type",
                JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (serviceType == null) return;

        String description = JOptionPane.showInputDialog(this, "Enter description:");
        if (description == null) return;

        ServiceRequest newRequest = new ServiceRequest(nextRequestId++, roomNumber, serviceType, description);
        requests[requestCount++] = newRequest;

        JOptionPane.showMessageDialog(this, "Service request added successfully!\nRequest ID: " + newRequest.getRequestId());
    }

    private void viewAllRequests() {
        if (requestCount == 0) {
            JOptionPane.showMessageDialog(this, "No service requests in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("Total Requests: " + requestCount + "\n\n");
        for (int i = 0; i < requestCount; i++) {
            ServiceRequest r = requests[i];
            sb.append("ID: ").append(r.getRequestId()).append(" | Room: ").append(r.getRoomNumber())
              .append(" | Type: ").append(r.getServiceType()).append(" | Status: ").append(r.getStatus()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Requests", JOptionPane.INFORMATION_MESSAGE);
    }

    private void assignStaffToRequest() {
        if (requestCount == 0 || staffCount == 0) {
            JOptionPane.showMessageDialog(this, "No requests or staff available.");
            return;
        }

        String reqStr = JOptionPane.showInputDialog(this, "Enter request ID to assign:");
        if (reqStr == null) return;
        int requestId = Integer.parseInt(reqStr);
        ServiceRequest request = findRequestById(requestId);

        if (request == null || !"Pending".equals(request.getStatus())) {
            JOptionPane.showMessageDialog(this, "Request not found or not pending!");
            return;
        }

        String staffStr = JOptionPane.showInputDialog(this, "Enter staff ID to assign:");
        if (staffStr == null) return;
        int staffId = Integer.parseInt(staffStr);
        ServiceStaff selectedStaff = findStaffById(staffId);

        if (selectedStaff == null || !"Available".equals(selectedStaff.getStatus())) {
            JOptionPane.showMessageDialog(this, "Staff not found or not available!");
            return;
        }

        request.setAssignedStaff(selectedStaff.getName());
        request.setStatus("In Progress");
        selectedStaff.setStatus("Busy");

        JOptionPane.showMessageDialog(this, "Staff assigned successfully!");
    }

    private void updateRequestStatus() {
        String reqStr = JOptionPane.showInputDialog(this, "Enter request ID:");
        if (reqStr == null) return;
        int requestId = Integer.parseInt(reqStr);
        ServiceRequest request = findRequestById(requestId);

        if (request == null) {
            JOptionPane.showMessageDialog(this, "Request not found!");
            return;
        }

        String[] statuses = {"Pending", "In Progress", "Completed"};
        String status = (String) JOptionPane.showInputDialog(this, "Select new status:", "Update Status",
                JOptionPane.QUESTION_MESSAGE, null, statuses, request.getStatus());
        
        if (status != null) {
            request.setStatus(status);
            JOptionPane.showMessageDialog(this, "Status updated successfully!");
        }
    }

    private void completeRequest() {
        String reqStr = JOptionPane.showInputDialog(this, "Enter request ID to complete:");
        if (reqStr == null) return;
        int requestId = Integer.parseInt(reqStr);
        ServiceRequest request = findRequestById(requestId);

        if (request == null || !"In Progress".equals(request.getStatus())) {
            JOptionPane.showMessageDialog(this, "Request not found or not in progress!");
            return;
        }

        request.setStatus("Completed");
        ServiceStaff assignedStaff = findStaffByName(request.getAssignedStaff());
        if (assignedStaff != null) {
            assignedStaff.setStatus("Available");
            assignedStaff.incrementTasks();
        }

        JOptionPane.showMessageDialog(this, "Request completed successfully!");
    }

    private void addStaff() {
        if (staffCount >= staff.length) {
            JOptionPane.showMessageDialog(this, "Staff database is full!");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter staff name:");
        if (name == null || name.isEmpty()) return;

        String[] roles = {"Cleaner", "Personal Assistant", "Maintenance"};
        String role = (String) JOptionPane.showInputDialog(this, "Select role:", "Role",
                JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
        if (role == null) return;

        ServiceStaff newStaff = new ServiceStaff(nextStaffId++, name, role);
        staff[staffCount++] = newStaff;

        JOptionPane.showMessageDialog(this, "Staff added successfully!\nStaff ID: " + newStaff.getStaffId());
    }

    private void viewAllStaff() {
        if (staffCount == 0) {
            JOptionPane.showMessageDialog(this, "No staff members in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("Total Staff: " + staffCount + "\n\n");
        for (int i = 0; i < staffCount; i++) {
            ServiceStaff s = staff[i];
            sb.append("ID: ").append(s.getStaffId()).append(" | Name: ").append(s.getName())
              .append(" | Role: ").append(s.getRole()).append(" | Status: ").append(s.getStatus()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Staff", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewPendingRequests() {
        if (requestCount == 0) {
            JOptionPane.showMessageDialog(this, "No requests.");
            return;
        }
        StringBuilder sb = new StringBuilder("Pending Requests:\n\n");
        boolean found = false;
        for (int i = 0; i < requestCount; i++) {
            if ("Pending".equals(requests[i].getStatus())) {
                ServiceRequest r = requests[i];
                sb.append("ID: ").append(r.getRequestId()).append(" | Room: ").append(r.getRoomNumber())
                  .append(" | Type: ").append(r.getServiceType()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No pending requests.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Pending Requests", JOptionPane.INFORMATION_MESSAGE);
    }

    private ServiceRequest findRequestById(int id) {
        for (int i = 0; i < requestCount; i++) {
            if (requests[i].getRequestId() == id) return requests[i];
        }
        return null;
    }

    private ServiceStaff findStaffById(int id) {
        for (int i = 0; i < staffCount; i++) {
            if (staff[i].getStaffId() == id) return staff[i];
        }
        return null;
    }

    private ServiceStaff findStaffByName(String name) {
        if (name == null) return null;
        for (int i = 0; i < staffCount; i++) {
            if (name.equals(staff[i].getName())) return staff[i];
        }
        return null;
    }

    
}
