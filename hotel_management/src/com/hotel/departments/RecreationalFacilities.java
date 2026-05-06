package com.hotel.departments;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class RecreationalFacilities extends JPanel {
    private Runnable backToMain;
    private ArrayList<String> bookings;

    public RecreationalFacilities(Runnable backToMain) {
        this.backToMain = backToMain;
        this.bookings = new ArrayList<>();
        setBackground(Color.WHITE);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("RECREATIONAL FACILITIES");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
            "Book Movie Session",
            "Book Gym / Sports Facility",
            "View All Bookings",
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
                bookMovieSession();
                break;
            case 2:
                bookSportsFacility();
                break;
            case 3:
                viewAllBookings();
                break;
            case 4:
                backToMain.run();
                break;
        }
    }

    private void bookMovieSession() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        JTextField movieField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField timeField = new JTextField();
        
        panel.add(new JLabel("Movie Name:"));
        panel.add(movieField);
        panel.add(new JLabel("Date (DD/MM/YYYY):"));
        panel.add(dateField);
        panel.add(new JLabel("Time (HH:MM):"));
        panel.add(timeField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Book Movie Session", 
                                                   JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String movie = movieField.getText().trim();
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            
            if (movie.isEmpty() || date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String booking = "Movie: " + movie + " on " + date + " at " + time;
            bookings.add(booking);
            JOptionPane.showMessageDialog(this, "Movie session booked successfully!\n" + booking, "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void bookSportsFacility() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        String[] sports = {"Gym", "Swimming Pool", "Tennis Court", "Basketball Court"};
        JComboBox<String> sportBox = new JComboBox<>(sports);
        JTextField dateField = new JTextField();
        JTextField timeField = new JTextField();
        
        panel.add(new JLabel("Select Facility:"));
        panel.add(sportBox);
        panel.add(new JLabel("Date (DD/MM/YYYY):"));
        panel.add(dateField);
        panel.add(new JLabel("Time (HH:MM):"));
        panel.add(timeField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Book Sports Facility", 
                                                   JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String sport = (String) sportBox.getSelectedItem();
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            
            if (date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out the date and time!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String booking = "Facility: " + sport + " on " + date + " at " + time;
            bookings.add(booking);
            JOptionPane.showMessageDialog(this, "Facility booked successfully!\n" + booking, "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewAllBookings() {
        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bookings have been made yet.", "Bookings", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder sb = new StringBuilder("Current Bookings:\n\n");
            for (int i = 0; i < bookings.size(); i++) {
                sb.append(i + 1).append(". ").append(bookings.get(i)).append("\n");
            }
            JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Bookings", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
