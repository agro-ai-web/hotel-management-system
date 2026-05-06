package com.hotel.utils;

import com.hotel.models.Room;
import com.hotel.models.Guest;
import com.hotel.models.Employee;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String GUESTS_FILE = "guests.txt";
    private static final String EMPLOYEES_FILE = "employees.txt";

    // Example of try-catch with multiple catches and finally
    public static List<Room> loadRooms() {
        List<Room> roomsList = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(ROOMS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    int roomNum = Integer.parseInt(parts[0]);
                    String type = parts[1];
                    double price = Double.parseDouble(parts[2]);
                    Room room = new Room(roomNum, type, price);
                    room.setStatus(parts[3]);
                    room.setCurrentGuest(parts[4]);
                    roomsList.add(room);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("rooms.txt not found. Starting with empty rooms list.");
        } catch (IOException e) {
            System.out.println("Error reading rooms file: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error parsing room data: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    System.out.println("Failed to close reader: " + e.getMessage());
                }
            }
        }
        return roomsList;
    }

    public static void saveRooms(Room[] rooms, int count) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            for (int i = 0; i < count; i++) {
                Room r = rooms[i];
                if (r != null) {
                    writer.println(r.getRoomNumber() + "," + r.getRoomType() + "," + r.getPricePerNight() + "," + r.getStatus() + "," + r.getCurrentGuest());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    public static List<Guest> loadGuests() {
        List<Guest> guestList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(GUESTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 9) {
                    int guestId = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String phone = parts[2];
                    String email = parts[3];
                    int roomNumber = Integer.parseInt(parts[4]);
                    String checkIn = parts[5];
                    String checkOut = parts[6];
                    int nights = Integer.parseInt(parts[7]);
                    double totalBill = Double.parseDouble(parts[8]);
                    guestList.add(new Guest(guestId, name, phone, email, roomNumber, checkIn, checkOut, nights, totalBill));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("guests.txt not found.");
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading guests: " + e.getMessage());
        }
        return guestList;
    }

    public static void saveGuests(Guest[] guests, int count) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(GUESTS_FILE))) {
            for (int i = 0; i < count; i++) {
                Guest g = guests[i];
                if (g != null) {
                    writer.println(g.getGuestId() + "," + g.getName() + "," + g.getPhoneNumber() + "," + g.getEmail() + "," 
                    + g.getRoomNumber() + "," + g.getCheckInDate() + "," + g.getCheckOutDate() + "," + g.getNumberOfNights() + "," + g.getTotalBill());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving guests: " + e.getMessage());
        }
    }

    public static List<Employee> loadEmployees() {
        List<Employee> employeeList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(EMPLOYEES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String pos = parts[2];
                    String phone = parts[3];
                    String hireDate = parts[4];
                    employeeList.add(new Employee(id, name, pos, phone, hireDate));
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("employees.txt not found.");
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading employees: " + e.getMessage());
        }
        return employeeList;
    }

    public static void saveEmployees(Employee[] employees, int count) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EMPLOYEES_FILE))) {
            for (int i = 0; i < count; i++) {
                Employee e = employees[i];
                if (e != null) {
                    writer.println(e.getId() + "," + e.getName() + "," + e.getPosition() + "," + e.getPhoneNumber() + "," + e.getHireDate());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving employees: " + e.getMessage());
        }
    }
}
