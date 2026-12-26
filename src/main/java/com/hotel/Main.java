
package com.hotel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.hotel.ui.CheckInOutPanel;
import com.hotel.ui.CustomerPanel;
import com.hotel.ui.PaymentPanel;
import com.hotel.ui.ReservationPanel;
import com.hotel.ui.RoomPanel;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Main application window
            JFrame frame = new JFrame(
                "Hotel Reservation Management System"
            );

            frame.setSize(1350, 850);
            frame.setMinimumSize(new Dimension(1100, 700));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            // Application tabs
            JTabbedPane tabbedPane = new JTabbedPane();

            tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
            tabbedPane.setBackground(
                new Color(245, 247, 250)
            );

            tabbedPane.addTab(
                "Customer Management",
                new CustomerPanel()
            );

            tabbedPane.addTab(
                "Room Management",
                new RoomPanel()
            );

            tabbedPane.addTab(
                "Reservation Management",
                new ReservationPanel()
            );

            tabbedPane.addTab(
                "Payment Management",
                new PaymentPanel()
            );

            tabbedPane.addTab(
                "Check In / Check Out",
                new CheckInOutPanel()
            );

            // Application heading
            JLabel title = new JLabel(
                "HOTEL RESERVATION MANAGEMENT SYSTEM",
                SwingConstants.CENTER
            );

            title.setFont(
                new Font("Arial", Font.BOLD, 24)
            );

            title.setForeground(
                new Color(30, 55, 90)
            );

            title.setBorder(
                BorderFactory.createEmptyBorder(20, 5, 20, 5)
            );

            // Add components to frame
            frame.add(title, BorderLayout.NORTH);
            frame.add(tabbedPane, BorderLayout.CENTER);

            // Display application
            frame.setVisible(true);
        });
    }
}
