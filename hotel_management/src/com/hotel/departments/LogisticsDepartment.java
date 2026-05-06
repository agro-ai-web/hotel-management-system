package com.hotel.departments;

import com.hotel.models.*;
import javax.swing.*;
import java.awt.*;

public class LogisticsDepartment extends JPanel {
    private Resource[] inventory = new Resource[100];
    private Delivery[] deliveries = new Delivery[100];
    private int resourceCount = 0;
    private int deliveryCount = 0;
    private int nextResourceId = 1;
    private int nextDeliveryId = 1;

    private Runnable backToMain;

    public LogisticsDepartment(Runnable backToMain) {
        this.backToMain = backToMain;
        setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("LOGISTICS DEPARTMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] options = {
            "Add Resource to Inventory", "View Full Inventory", "Update Stock Quantity",
            "View Low Stock Items", "Schedule Delivery", "View All Deliveries",
            "Receive Delivery", "View Inventory by Category", "Search Resource", "Exit"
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
                case 1: addResource(); break;
                case 2: viewInventory(); break;
                case 3: updateStock(); break;
                case 4: viewLowStock(); break;
                case 5: scheduleDelivery(); break;
                case 6: viewDeliveries(); break;
                case 7: receiveDelivery(); break;
                case 8: viewInventoryByCategory(); break;
                case 9: searchResource(); break;
                case 10: backToMain.run(); break;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format entered!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addResource() {
        if (resourceCount >= inventory.length) {
            JOptionPane.showMessageDialog(this, "Inventory is full!");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter resource name:");
        if (name == null || name.isEmpty()) return;

        String[] categories = {"Kitchen Supplies", "Toiletries", "Cleaning Supplies", "Linens"};
        String category = (String) JOptionPane.showInputDialog(this, "Select category:", "Category",
                JOptionPane.QUESTION_MESSAGE, null, categories, categories[0]);
        if (category == null) return;

        String qtyStr = JOptionPane.showInputDialog(this, "Enter initial quantity:");
        if (qtyStr == null) return;
        int quantity = Integer.parseInt(qtyStr);

        String minStr = JOptionPane.showInputDialog(this, "Enter minimum stock level:");
        if (minStr == null) return;
        int minStock = Integer.parseInt(minStr);

        String supplier = JOptionPane.showInputDialog(this, "Enter supplier name:");
        if (supplier == null) return;

        Resource newResource = new Resource(nextResourceId++, name, category, quantity, minStock, supplier);
        inventory[resourceCount++] = newResource;

        JOptionPane.showMessageDialog(this, "Resource added to inventory!\nResource ID: " + newResource.getResourceId());
    }

    private void viewInventory() {
        if (resourceCount == 0) {
            JOptionPane.showMessageDialog(this, "Inventory is empty.");
            return;
        }
        StringBuilder sb = new StringBuilder("Full Inventory:\n\n");
        for (int i = 0; i < resourceCount; i++) {
            Resource r = inventory[i];
            sb.append("ID: ").append(r.getResourceId()).append(" | Name: ").append(r.getName())
              .append(" | Qty: ").append(r.getQuantity()).append(" | Supplier: ").append(r.getSupplier()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Inventory", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateStock() {
        String resIdStr = JOptionPane.showInputDialog(this, "Enter resource ID:");
        if (resIdStr == null) return;
        int resourceId = Integer.parseInt(resIdStr);
        Resource resource = findResourceById(resourceId);

        if (resource == null) {
            JOptionPane.showMessageDialog(this, "Resource not found!");
            return;
        }

        String[] options = {"Add to stock", "Remove from stock", "Set new quantity"};
        String choice = (String) JOptionPane.showInputDialog(this, "Current quantity: " + resource.getQuantity() + "\nSelect option:",
                "Update Stock", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice == null) return;

        String amtStr = JOptionPane.showInputDialog(this, "Enter amount:");
        if (amtStr == null) return;
        int amount = Integer.parseInt(amtStr);

        if (choice.equals("Add to stock")) {
            resource.addQuantity(amount);
        } else if (choice.equals("Remove from stock")) {
            if (amount > resource.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Not enough stock!");
                return;
            }
            resource.removeQuantity(amount);
        } else {
            resource.setQuantity(amount);
        }

        JOptionPane.showMessageDialog(this, "Stock updated! New quantity: " + resource.getQuantity());
    }

    private void viewLowStock() {
        if (resourceCount == 0) {
            JOptionPane.showMessageDialog(this, "Inventory is empty.");
            return;
        }
        StringBuilder sb = new StringBuilder("Low Stock Items:\n\n");
        boolean found = false;
        for (int i = 0; i < resourceCount; i++) {
            if (inventory[i].isLowStock()) {
                Resource r = inventory[i];
                sb.append("ID: ").append(r.getResourceId()).append(" | Name: ").append(r.getName())
                  .append(" | Qty: ").append(r.getQuantity()).append(" (Min: ").append(r.getMinStockLevel()).append(")\n");
                found = true;
            }
        }
        if (!found) sb.append("All items are properly stocked.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Low Stock", JOptionPane.INFORMATION_MESSAGE);
    }

    private void scheduleDelivery() {
        if (deliveryCount >= deliveries.length) {
            JOptionPane.showMessageDialog(this, "Delivery database is full!");
            return;
        }

        String resourceName = JOptionPane.showInputDialog(this, "Enter resource name:");
        if (resourceName == null) return;

        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (qtyStr == null) return;
        int quantity = Integer.parseInt(qtyStr);

        String supplier = JOptionPane.showInputDialog(this, "Enter supplier name:");
        String deliveryDate = JOptionPane.showInputDialog(this, "Enter delivery date (DD/MM/YYYY):");

        Delivery newDelivery = new Delivery(nextDeliveryId++, resourceName, quantity, supplier, deliveryDate);
        deliveries[deliveryCount++] = newDelivery;

        JOptionPane.showMessageDialog(this, "Delivery scheduled successfully!\nDelivery ID: " + newDelivery.getDeliveryId());
    }

    private void viewDeliveries() {
        if (deliveryCount == 0) {
            JOptionPane.showMessageDialog(this, "No deliveries scheduled.");
            return;
        }
        StringBuilder sb = new StringBuilder("All Deliveries:\n\n");
        for (int i = 0; i < deliveryCount; i++) {
            Delivery d = deliveries[i];
            sb.append("ID: ").append(d.getDeliveryId()).append(" | Resource: ").append(d.getResourceName())
              .append(" | Qty: ").append(d.getQuantity()).append(" | Status: ").append(d.getStatus()).append("\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Deliveries", JOptionPane.INFORMATION_MESSAGE);
    }

    private void receiveDelivery() {
        String delIdStr = JOptionPane.showInputDialog(this, "Enter delivery ID to receive:");
        if (delIdStr == null) return;
        int deliveryId = Integer.parseInt(delIdStr);
        Delivery delivery = findDeliveryById(deliveryId);

        if (delivery == null) {
            JOptionPane.showMessageDialog(this, "Delivery not found!");
            return;
        }
        if ("Delivered".equals(delivery.getStatus())) {
            JOptionPane.showMessageDialog(this, "This delivery has already been received!");
            return;
        }

        delivery.setStatus("Delivered");
        Resource resource = findResourceByName(delivery.getResourceName());
        if (resource != null) {
            resource.addQuantity(delivery.getQuantity());
            JOptionPane.showMessageDialog(this, "Delivery received and inventory updated!\nNew quantity: " + resource.getQuantity());
        } else {
            JOptionPane.showMessageDialog(this, "Delivery received!\nNote: Resource not found in inventory. Please add it manually.");
        }
    }

    private void viewInventoryByCategory() {
        String[] categories = {"Kitchen Supplies", "Toiletries", "Cleaning Supplies", "Linens"};
        String category = (String) JOptionPane.showInputDialog(this, "Select category:", "Category",
                JOptionPane.QUESTION_MESSAGE, null, categories, categories[0]);
        if (category == null) return;

        StringBuilder sb = new StringBuilder(category + ":\n\n");
        boolean found = false;
        for (int i = 0; i < resourceCount; i++) {
            if (inventory[i].getCategory().equals(category)) {
                Resource r = inventory[i];
                sb.append("ID: ").append(r.getResourceId()).append(" | Name: ").append(r.getName())
                  .append(" | Qty: ").append(r.getQuantity()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No items in this category.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), category, JOptionPane.INFORMATION_MESSAGE);
    }

    private void searchResource() {
        String name = JOptionPane.showInputDialog(this, "Enter resource name to search:");
        if (name == null || name.isEmpty()) return;
        name = name.toLowerCase();

        StringBuilder sb = new StringBuilder("Search Results:\n\n");
        boolean found = false;
        for (int i = 0; i < resourceCount; i++) {
            if (inventory[i].getName().toLowerCase().contains(name)) {
                Resource r = inventory[i];
                sb.append("ID: ").append(r.getResourceId()).append(" | Name: ").append(r.getName())
                  .append(" | Qty: ").append(r.getQuantity()).append("\n");
                found = true;
            }
        }
        if (!found) sb.append("No resources found.");
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(sb.toString(), 15, 30)), "Search Results", JOptionPane.INFORMATION_MESSAGE);
    }

    private Resource findResourceById(int id) {
        for (int i = 0; i < resourceCount; i++) {
            if (inventory[i].getResourceId() == id) return inventory[i];
        }
        return null;
    }

    private Resource findResourceByName(String name) {
        for (int i = 0; i < resourceCount; i++) {
            if (inventory[i].getName().equalsIgnoreCase(name)) return inventory[i];
        }
        return null;
    }

    private Delivery findDeliveryById(int id) {
        for (int i = 0; i < deliveryCount; i++) {
            if (deliveries[i].getDeliveryId() == id) return deliveries[i];
        }
        return null;
    }

    
}
