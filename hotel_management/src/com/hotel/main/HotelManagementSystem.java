package com.hotel.main;

import com.hotel.departments.*;

import javax.swing.*;
import java.awt.*;

public class HotelManagementSystem extends JFrame {
    private CardLayout cardLayout;
    private JPanel cardsPanel;

    // Persisted instances
    private FrontOffice frontOffice;
    private HiringDepartment hiringDepartment;
    private AirCompanyDepartment airCompanyDepartment;
    private ServiceDepartment serviceDepartment;
    private CulinaryDepartment culinaryDepartment;
    private LogisticsDepartment logisticsDepartment;
    private SalesMarketingDepartment salesMarketingDepartment;
    private RecreationalFacilities recreationalFacilities;

    public HotelManagementSystem() {
        setTitle("Hotel Management System");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        Runnable backToMain = () -> cardLayout.show(cardsPanel, "MainMenu");

        // Initialize panels once to preserve state
        frontOffice = new FrontOffice(backToMain);
        hiringDepartment = new HiringDepartment(backToMain);
        airCompanyDepartment = new AirCompanyDepartment(backToMain);
        serviceDepartment = new ServiceDepartment(backToMain);
        culinaryDepartment = new CulinaryDepartment(backToMain);
        logisticsDepartment = new LogisticsDepartment(backToMain);
        salesMarketingDepartment = new SalesMarketingDepartment(backToMain);
        recreationalFacilities = new RecreationalFacilities(backToMain);

        cardsPanel.add(createMainMenu(), "MainMenu");
        cardsPanel.add(hiringDepartment, "HiringDepartment");
        cardsPanel.add(serviceDepartment, "ServiceDepartment");
        cardsPanel.add(frontOffice, "FrontOffice");
        cardsPanel.add(culinaryDepartment, "CulinaryDepartment");
        cardsPanel.add(logisticsDepartment, "LogisticsDepartment");
        cardsPanel.add(airCompanyDepartment, "AirCompanyDepartment");
        cardsPanel.add(salesMarketingDepartment, "SalesMarketingDepartment");
        cardsPanel.add(recreationalFacilities, "RecreationalFacilities");

        add(cardsPanel);
        cardLayout.show(cardsPanel, "MainMenu");
    }

    private JPanel createMainMenu() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("HOTEL MANAGEMENT SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        String[] departments = {
            "Hiring Department",
            "Service Department",
            "Front Office (Check-in/out & Booking)",
            "Culinary Department",
            "Logistics Department",
            "Air Company Collaboration",
            "Sales/Marketing Department",
            "Recreational Facilities",
            "About System",
            "Exit"
        };

        for (int i = 0; i < departments.length; i++) {
            JButton btn = new JButton(departments[i]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(300, 40));
            final int index = i;
            btn.addActionListener(e -> handleButtonClick(index + 1));
            mainPanel.add(btn);
            mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        return mainPanel;
    }

    private void handleButtonClick(int choice) {
        try {
            switch (choice) {
                case 1:
                    cardLayout.show(cardsPanel, "HiringDepartment");
                    break;
                case 2:
                    cardLayout.show(cardsPanel, "ServiceDepartment");
                    break;
                case 3:
                    cardLayout.show(cardsPanel, "FrontOffice");
                    break;
                case 4:
                    cardLayout.show(cardsPanel, "CulinaryDepartment");
                    break;
                case 5:
                    cardLayout.show(cardsPanel, "LogisticsDepartment");
                    break;
                case 6:
                    cardLayout.show(cardsPanel, "AirCompanyDepartment");
                    break;
                case 7:
                    cardLayout.show(cardsPanel, "SalesMarketingDepartment");
                    break;
                case 8:
                    cardLayout.show(cardsPanel, "RecreationalFacilities");
                    break;
                case 9:
                    JOptionPane.showMessageDialog(this,
                            "Hotel Management System\nVersion: 1.0\n\nA full-featured system to manage hotel operations.",
                            "About", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 10:
                    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        System.exit(0);
                    }
                    break;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Run GUI in Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            
            new HotelManagementSystem().setVisible(true);
        });
    }
}
