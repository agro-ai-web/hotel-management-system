package com.hotel.departments;

import com.hotel.models.*;
import com.hotel.utils.DataManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FrontOffice extends JPanel {
    private Room[] rooms = new Room[100];
    private Guest[] guests = new Guest[200];
    private int roomCount = 0;
    private int guestCount = 0;
    private int nextGuestId = 1;

    private Runnable backToMain;

    public FrontOffice(Runnable backToMain) {
        this.backToMain = backToMain;
        // Load data
        loadData();

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("FRONT OFFICE");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
                "Add Room", "View All Rooms", "View Available Rooms",
                "Check-In Guest", "Check-Out Guest", "View All Guests",
                "Search Guest", "View Occupied Rooms", "Exit"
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
        List<Room> loadedRooms = DataManager.loadRooms();
        for (Room r : loadedRooms) {
            if (roomCount < rooms.length) {
                rooms[roomCount++] = r;
            }
        }
        List<Guest> loadedGuests = DataManager.loadGuests();
        for (Guest g : loadedGuests) {
            if (guestCount < guests.length) {
                guests[guestCount++] = g;
                if (g.getGuestId() >= nextGuestId) {
                    nextGuestId = g.getGuestId() + 1;
                }
            }
        }
    }

    private void saveData() {
        DataManager.saveRooms(rooms, roomCount);
        DataManager.saveGuests(guests, guestCount);
    }

    private void handleAction(int choice) {
        try {
            switch (choice) {
                case 1: addRoom(); break;
                case 2: viewAllRooms(); break;
                case 3: viewAvailableRooms(); break;
                case 4: checkInGuest(); break;
                case 5: checkOutGuest(); break;
                case 6: viewAllGuests(); break;
                case 7: searchGuest(); break;
                case 8: viewOccupiedRooms(); break;
                case 9: backToMain.run(); break;
            }
            saveData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format entered!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRoom() {
        if (roomCount >= rooms.length) {
            JOptionPane.showMessageDialog(this, "Room database is full!");
            return;
        }
        String roomNumStr = JOptionPane.showInputDialog(this, "Enter room number:");
        if (roomNumStr == null) return;
        int roomNumber = Integer.parseInt(roomNumStr);

        if (findRoomByNumber(roomNumber) != null) {
            JOptionPane.showMessageDialog(this, "Room number already exists!");
            return;
        }

        String[] types = {"Single", "Double", "Suite"};
        String roomType = (String) JOptionPane.showInputDialog(this, "Select room type:", "Room Type",
                JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (roomType == null) return;

        String priceStr = JOptionPane.showInputDialog(this, "Enter price per night: $");
        if (priceStr == null) return;
        double price = Double.parseDouble(priceStr);

        rooms[roomCount++] = new Room(roomNumber, roomType, price);
        JOptionPane.showMessageDialog(this, "Room added successfully!");
    }

    private void viewAllRooms() {
        if (roomCount == 0) {
            JOptionPane.showMessageDialog(this, "No rooms in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("Total Rooms: " + roomCount + "\n\n");
        for (int i = 0; i < roomCount; i++) {
            Room r = rooms[i];
            sb.append("Room ").append(r.getRoomNumber()).append(" | ").append(r.getRoomType())
                    .append(" | $").append(r.getPricePerNight()).append(" | ").append(r.getStatus()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Rooms", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewAvailableRooms() {
        StringBuilder sb = new StringBuilder("Available Rooms:\n\n");
        boolean found = false;
        for (int i = 0; i < roomCount; i++) {
            if ("Available".equals(rooms[i].getStatus())) {
                Room r = rooms[i];
                sb.append("Room ").append(r.getRoomNumber()).append(" | ").append(r.getRoomType())
                        .append(" | $").append(r.getPricePerNight()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No available rooms.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Available Rooms", JOptionPane.INFORMATION_MESSAGE);
    }

    private void checkInGuest() {
        if (roomCount == 0) {
            JOptionPane.showMessageDialog(this, "No rooms available.");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter guest name:");
        if (name == null || name.isEmpty()) return;

        String phone = JOptionPane.showInputDialog(this, "Enter phone number:");
        String email = JOptionPane.showInputDialog(this, "Enter email:");

        String roomNumStr = JOptionPane.showInputDialog(this, "Enter room number to book:");
        if (roomNumStr == null) return;
        int roomNumber = Integer.parseInt(roomNumStr);

        Room selectedRoom = findRoomByNumber(roomNumber);
        if (selectedRoom == null || !"Available".equals(selectedRoom.getStatus())) {
            JOptionPane.showMessageDialog(this, "Room not found or not available!");
            return;
        }

        String checkInDate = JOptionPane.showInputDialog(this, "Enter check-in date (DD/MM/YYYY):");
        String checkOutDate = JOptionPane.showInputDialog(this, "Enter check-out date (DD/MM/YYYY):");
        
        String nightsStr = JOptionPane.showInputDialog(this, "Enter number of nights:");
        if (nightsStr == null) return;
        int nights = Integer.parseInt(nightsStr);

        double totalBill = selectedRoom.getPricePerNight() * nights;

        Guest newGuest = new Guest(nextGuestId++, name, phone, email, roomNumber, checkInDate, checkOutDate, nights, totalBill);
        guests[guestCount++] = newGuest;

        selectedRoom.setStatus("Occupied");
        selectedRoom.setCurrentGuest(name);

        JOptionPane.showMessageDialog(this, "Guest checked in!\nGuest ID: " + newGuest.getGuestId() + "\nTotal Bill: $" + totalBill);
    }

    private void checkOutGuest() {
        String idStr = JOptionPane.showInputDialog(this, "Enter guest ID to check out:");
        if (idStr == null) return;
        int guestId = Integer.parseInt(idStr);

        Guest guest = findGuestById(guestId);
        if (guest == null) {
            JOptionPane.showMessageDialog(this, "Guest not found!");
            return;
        }

        Room room = findRoomByNumber(guest.getRoomNumber());
        if (room != null) {
            room.setStatus("Available");
            room.setCurrentGuest("None");
        }

        JOptionPane.showMessageDialog(this, "Guest checked out successfully!\nTotal Bill: $" + guest.getTotalBill());
    }

    private void viewAllGuests() {
        if (guestCount == 0) {
            JOptionPane.showMessageDialog(this, "No guests in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("Total Guests: " + guestCount + "\n\n");
        for (int i = 0; i < guestCount; i++) {
            Guest g = guests[i];
            sb.append("ID: ").append(g.getGuestId()).append(" | Name: ").append(g.getName())
                    .append(" | Room: ").append(g.getRoomNumber()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Guests", JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchGuest() {
        String name = JOptionPane.showInputDialog(this, "Enter guest name to search:");
        if (name == null || name.isEmpty()) return;
        name = name.toLowerCase();

        StringBuilder sb = new StringBuilder("Search Results:\n\n");
        boolean found = false;
        for (int i = 0; i < guestCount; i++) {
            if (guests[i].getName().toLowerCase().contains(name)) {
                Guest g = guests[i];
                sb.append("ID: ").append(g.getGuestId()).append(" | Name: ").append(g.getName())
                        .append(" | Room: ").append(g.getRoomNumber()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No guests found.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Search Results", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewOccupiedRooms() {
        StringBuilder sb = new StringBuilder("Occupied Rooms:\n\n");
        boolean found = false;
        for (int i = 0; i < roomCount; i++) {
            if ("Occupied".equals(rooms[i].getStatus())) {
                Room r = rooms[i];
                sb.append("Room ").append(r.getRoomNumber()).append(" | Guest: ").append(r.getCurrentGuest()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No occupied rooms.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Occupied Rooms", JOptionPane.INFORMATION_MESSAGE);
    }

    private Room findRoomByNumber(int roomNumber) {
        for (int i = 0; i < roomCount; i++) {
            if (rooms[i].getRoomNumber() == roomNumber) return rooms[i];
        }
        return null;
    }

    private Guest findGuestById(int id) {
        for (int i = 0; i < guestCount; i++) {
            if (guests[i].getGuestId() == id) return guests[i];
        }
        return null;
    }

    
}
