package com.hotel.departments;

import com.hotel.models.*;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class AirCompanyDepartment extends JPanel {
    private Flight[] flights = new Flight[100];
    private Ticket[] tickets = new Ticket[200];
    private int flightCount = 0;
    private int ticketCount = 0;
    private int nextFlightId = 1;
    private int nextTicketId = 1;

    private JTextField flightNumberField;
    private JTextField destinationField;
    private JTextField dateField;

    private Runnable backToMain;

    public AirCompanyDepartment(Runnable backToMain) {
        this.backToMain = backToMain;
        setBackground(Color.WHITE);

        // Main Layout
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL (Menu Buttons) ---
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        topPanel.setBackground(Color.LIGHT_GRAY);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.BLACK));

        String[] menuItems = {"FLIGHTS", "BOOKING", "SEATS", "PRICES", "EXIT"};
        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setFont(new Font("Arial", Font.BOLD, 10));
            btn.setBackground(Color.LIGHT_GRAY);
            btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            btn.setFocusPainted(false);
            btn.setMargin(new Insets(5, 10, 5, 10));
            
            if (item.equals("EXIT")) {
                btn.addActionListener(e -> backToMain.run());
            } else if (item.equals("FLIGHTS")) {
                btn.addActionListener(e -> viewAllFlights());
            } else if (item.equals("BOOKING")) {
                btn.addActionListener(e -> viewAllBookings());
            } else {
                btn.addActionListener(e -> JOptionPane.showMessageDialog(this, item + " module coming soon."));
            }
            topPanel.add(btn);
        }
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL (Form) ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title "AIR TICKETS"
        JLabel titleLabel = new JLabel("AIR TICKETS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(titleLabel);
        
        // Thick black line below title
        JSeparator separator = new JSeparator();
        separator.setForeground(Color.BLACK);
        separator.setBackground(Color.BLACK);
        separator.setMaximumSize(new Dimension(400, 4));
        separator.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(separator);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Form Fields
        flightNumberField = createStyledTextField("FLIGHT #:", centerPanel);
        destinationField = createStyledTextField("DESTINATION:", centerPanel);
        dateField = createStyledTextField("DATE:", centerPanel);

        add(centerPanel, BorderLayout.CENTER);

        // --- BOTTOM PANEL (Print Button) ---
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));
        bottomPanel.setLayout(new BorderLayout());

        JButton printBtn = new JButton("TICKET PRINT");
        printBtn.setFont(new Font("Arial", Font.BOLD, 16));
        printBtn.setBackground(Color.LIGHT_GRAY);
        printBtn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        printBtn.setFocusPainted(false);
        printBtn.setPreferredSize(new Dimension(0, 50));
        printBtn.addActionListener(e -> printTicket());
        
        bottomPanel.add(printBtn, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load dummy data for demonstration
        loadDummyData();
    }

    private JTextField createStyledTextField(String labelText, JPanel parentPanel) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        parentPanel.add(label);

        JTextField textField = new JTextField();
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        textField.setPreferredSize(new Dimension(400, 40));
        textField.setBackground(new Color(230, 255, 255)); // Light cyan
        textField.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        parentPanel.add(textField);
        parentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        return textField;
    }

    private void printTicket() {
        String fn = flightNumberField.getText().trim();
        String dest = destinationField.getText().trim();
        String date = dateField.getText().trim();
        
        if (fn.isEmpty() || dest.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields before printing.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Ticket newTicket = new Ticket(nextTicketId++, "Guest", 0, fn, "AirCompany", dest, date, 150.0, date);
        tickets[ticketCount++] = newTicket;

        String receipt = "=== FLIGHT TICKET ===\n" +
                         "Ticket ID: " + newTicket.getTicketId() + "\n" +
                         "Flight #: " + fn + "\n" +
                         "Destination: " + dest + "\n" +
                         "Date: " + date + "\n" +
                         "=====================";
                         
        JOptionPane.showMessageDialog(this, receipt, "Ticket Printed", JOptionPane.INFORMATION_MESSAGE);
        
        flightNumberField.setText("");
        destinationField.setText("");
        dateField.setText("");
    }

    private void loadDummyData() {
        flights[flightCount++] = new Flight(nextFlightId++, "FL123", "Emirates", "Dubai", "20/12/2026 10:00", 500, 200);
        flights[flightCount++] = new Flight(nextFlightId++, "FL456", "Qatar Airways", "Doha", "21/12/2026 14:00", 450, 150);
    }

    private void viewAllFlights() {
        if (flightCount == 0) {
            JOptionPane.showMessageDialog(this, "No flights available.");
            return;
        }
        StringBuilder sb = new StringBuilder("All Flights:\n\n");
        for (int i = 0; i < flightCount; i++) {
            Flight f = flights[i];
            sb.append(f.getFlightNumber()).append(" - ").append(f.getAirline())
              .append(" to ").append(f.getDestination()).append(" | Seats: ").append(f.getAvailableSeats()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Flights", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void viewAllBookings() {
        if (ticketCount == 0) {
            JOptionPane.showMessageDialog(this, "No bookings found.");
            return;
        }
        StringBuilder sb = new StringBuilder("All Bookings:\n\n");
        for (int i = 0; i < ticketCount; i++) {
            Ticket t = tickets[i];
            sb.append("Ticket ID: ").append(t.getTicketId()).append(" | Flight: ").append(t.getFlightNumber())
              .append(" | Dest: ").append(t.getDestination()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Bookings", JOptionPane.INFORMATION_MESSAGE);
    }

    
}
