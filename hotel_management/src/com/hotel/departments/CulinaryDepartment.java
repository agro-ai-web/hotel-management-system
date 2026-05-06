package com.hotel.departments;

import com.hotel.models.*;
import com.hotel.models.MenuItem;
import javax.swing.*;
import java.awt.*;

public class CulinaryDepartment extends JPanel {
    private MenuItem[] menuItems = new MenuItem[100];
    private Order[] orders = new Order[200];
    private int menuCount = 0;
    private int orderCount = 0;
    private int nextItemId = 1;
    private int nextOrderId = 1;

    private Runnable backToMain;

    public CulinaryDepartment(Runnable backToMain) {
        this.backToMain = backToMain;
        setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("CULINARY DEPARTMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
            "Add Menu Item", "View Menu", "Create New Order",
            "View All Orders", "Update Order Status", "View Pending Orders",
            "Complete Order", "Update Item Availability", "View Orders by Status", "Exit"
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
                case 1: addMenuItem(); break;
                case 2: viewMenu(); break;
                case 3: createOrder(); break;
                case 4: viewAllOrders(); break;
                case 5: updateOrderStatus(); break;
                case 6: viewPendingOrders(); break;
                case 7: completeOrder(); break;
                case 8: updateItemAvailability(); break;
                case 9: viewOrdersByStatus(); break;
                case 10: backToMain.run(); break;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format entered!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addMenuItem() {
        if (menuCount >= menuItems.length) {
            JOptionPane.showMessageDialog(this, "Menu is full!");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter item name:");
        if (name == null || name.isEmpty()) return;

        String[] categories = {"Appetizer", "Main Course", "Dessert", "Beverage"};
        String category = (String) JOptionPane.showInputDialog(this, "Select category:", "Category",
                JOptionPane.QUESTION_MESSAGE, null, categories, categories[0]);
        if (category == null) return;

        String priceStr = JOptionPane.showInputDialog(this, "Enter price: $");
        if (priceStr == null) return;
        double price = Double.parseDouble(priceStr);

        MenuItem newItem = new MenuItem(nextItemId++, name, category, price);
        menuItems[menuCount++] = newItem;

        JOptionPane.showMessageDialog(this, "Menu item added successfully!\nItem ID: " + newItem.getItemId());
    }

    private void viewMenu() {
        if (menuCount == 0) {
            JOptionPane.showMessageDialog(this, "Menu is empty.");
            return;
        }
        StringBuilder sb = new StringBuilder("Restaurant Menu:\n\n");
        for (int i = 0; i < menuCount; i++) {
            MenuItem item = menuItems[i];
            sb.append("ID: ").append(item.getItemId()).append(" | ").append(item.getName())
              .append(" | ").append(item.getCategory()).append(" | $").append(item.getPrice())
              .append(" | ").append(item.isAvailable() ? "Available" : "Unavailable").append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Menu", JOptionPane.INFORMATION_MESSAGE);
    }

    private void createOrder() {
        if (menuCount == 0) {
            JOptionPane.showMessageDialog(this, "No menu items available.");
            return;
        }

        String roomStr = JOptionPane.showInputDialog(this, "Enter room number:");
        if (roomStr == null) return;
        int roomNumber = Integer.parseInt(roomStr);

        String customerName = JOptionPane.showInputDialog(this, "Enter customer name:");
        String orderTime = JOptionPane.showInputDialog(this, "Enter order time (HH:MM):");

        Order newOrder = new Order(nextOrderId++, roomNumber, customerName, orderTime);

        boolean addingItems = true;
        while (addingItems) {
            String itemIdStr = JOptionPane.showInputDialog(this, "Enter item ID to add (0 to finish):");
            if (itemIdStr == null) return;
            int itemId = Integer.parseInt(itemIdStr);

            if (itemId == 0) {
                addingItems = false;
            } else {
                MenuItem item = findMenuItemById(itemId);
                if (item == null) {
                    JOptionPane.showMessageDialog(this, "Item not found!");
                } else if (!item.isAvailable()) {
                    JOptionPane.showMessageDialog(this, "Item not available!");
                } else {
                    newOrder.addItem(item.getName(), item.getPrice());
                    JOptionPane.showMessageDialog(this, "Added: " + item.getName());
                }
            }
        }

        if (newOrder.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No items added. Order cancelled.");
            return;
        }

        orders[orderCount++] = newOrder;
        JOptionPane.showMessageDialog(this, "Order created!\nOrder ID: " + newOrder.getOrderId() + "\nTotal: $" + newOrder.getTotalPrice());
    }

    private void viewAllOrders() {
        if (orderCount == 0) {
            JOptionPane.showMessageDialog(this, "No orders in the system.");
            return;
        }
        StringBuilder sb = new StringBuilder("All Orders:\n\n");
        for (int i = 0; i < orderCount; i++) {
            Order o = orders[i];
            sb.append("ID: ").append(o.getOrderId()).append(" | Room: ").append(o.getRoomNumber())
              .append(" | Status: ").append(o.getStatus()).append(" | Total: $").append(o.getTotalPrice()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "All Orders", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateOrderStatus() {
        String orderIdStr = JOptionPane.showInputDialog(this, "Enter order ID:");
        if (orderIdStr == null) return;
        int orderId = Integer.parseInt(orderIdStr);
        Order order = findOrderById(orderId);

        if (order == null) {
            JOptionPane.showMessageDialog(this, "Order not found!");
            return;
        }

        String[] statuses = {"Pending", "Preparing", "Ready", "Delivered"};
        String status = (String) JOptionPane.showInputDialog(this, "Select new status:", "Update Status",
                JOptionPane.QUESTION_MESSAGE, null, statuses, order.getStatus());

        if (status != null) {
            order.setStatus(status);
            JOptionPane.showMessageDialog(this, "Status updated successfully!");
        }
    }

    private void viewPendingOrders() {
        displayOrdersByStatusFilter("Pending");
    }

    private void completeOrder() {
        String orderIdStr = JOptionPane.showInputDialog(this, "Enter order ID to deliver:");
        if (orderIdStr == null) return;
        int orderId = Integer.parseInt(orderIdStr);
        Order order = findOrderById(orderId);

        if (order == null || !"Ready".equals(order.getStatus())) {
            JOptionPane.showMessageDialog(this, "Order not found or not ready!");
            return;
        }

        order.setStatus("Delivered");
        JOptionPane.showMessageDialog(this, "Order delivered successfully!");
    }

    private void updateItemAvailability() {
        String itemIdStr = JOptionPane.showInputDialog(this, "Enter item ID to update:");
        if (itemIdStr == null) return;
        int itemId = Integer.parseInt(itemIdStr);
        MenuItem item = findMenuItemById(itemId);

        if (item == null) {
            JOptionPane.showMessageDialog(this, "Item not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, "Is this item available?", "Availability", JOptionPane.YES_NO_OPTION);
        item.setAvailable(choice == JOptionPane.YES_OPTION);
        JOptionPane.showMessageDialog(this, "Item availability updated!");
    }

    private void viewOrdersByStatus() {
        String[] statuses = {"Pending", "Preparing", "Ready", "Delivered"};
        String status = (String) JOptionPane.showInputDialog(this, "Select status:", "View Orders",
                JOptionPane.QUESTION_MESSAGE, null, statuses, statuses[0]);

        if (status != null) {
            displayOrdersByStatusFilter(status);
        }
    }

    private void displayOrdersByStatusFilter(String status) {
        StringBuilder sb = new StringBuilder(status + " Orders:\n\n");
        boolean found = false;
        for (int i = 0; i < orderCount; i++) {
            if (status.equals(orders[i].getStatus())) {
                Order o = orders[i];
                sb.append("ID: ").append(o.getOrderId()).append(" | Room: ").append(o.getRoomNumber()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No orders found.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), status + " Orders", JOptionPane.INFORMATION_MESSAGE);
    }

    private MenuItem findMenuItemById(int id) {
        for (int i = 0; i < menuCount; i++) {
            if (menuItems[i].getItemId() == id) return menuItems[i];
        }
        return null;
    }

    private Order findOrderById(int id) {
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].getOrderId() == id) return orders[i];
        }
        return null;
    }

    
}
