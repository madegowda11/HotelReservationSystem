
package com.hotel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.hotel.dao.ReservationDAO;
import com.hotel.model.Reservation;
import com.hotel.util.TableStyler;

public class CheckInOutPanel extends JPanel {

    private final ReservationDAO reservationDAO;
    private JTable reservationTable;
    private DefaultTableModel tableModel;

    public CheckInOutPanel() {

        reservationDAO = new ReservationDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        createTable();
        createButtons();

        loadReservations();
    }

    // Create reservation table
    private void createTable() {

        String[] columns = {
                "Reservation ID",
                "Booking Reference",
                "Customer ID",
                "Room ID",
                "Check-in",
                "Check-out",
                "Total Amount",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationTable = new JTable(tableModel);
        TableStyler.styleTable(reservationTable);

        JScrollPane scrollPane = new JScrollPane(reservationTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Reservation Details"));

        add(scrollPane, BorderLayout.CENTER);
    }

    // Create action buttons
    private void createButtons() {

        JButton checkInButton = new JButton("Check In");
        JButton checkOutButton = new JButton("Check Out");
        JButton refreshButton = new JButton("Refresh");

        styleButton(checkInButton);
        styleButton(checkOutButton);
        styleButton(refreshButton);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.setBackground(new Color(245, 247, 250));

        buttonPanel.add(checkInButton);
        buttonPanel.add(checkOutButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        checkInButton.addActionListener(e -> checkInGuest());
        checkOutButton.addActionListener(e -> checkOutGuest());
        refreshButton.addActionListener(e -> loadReservations());
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(30, 55, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Check in guest
    private void checkInGuest() {

        int reservationId = getSelectedReservationId();

        if (reservationId == -1) {
            return;
        }

        try {

            boolean success =
                    reservationDAO.checkInReservation(reservationId);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Guest checked in successfully!");
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Only BOOKED reservations can be checked in.");
            }

            loadReservations();

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // Check out guest
    private void checkOutGuest() {

        int reservationId = getSelectedReservationId();

        if (reservationId == -1) {
            return;
        }

        try {

            boolean success =
                    reservationDAO.checkOutReservation(reservationId);

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Guest checked out successfully!");
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Only CHECKED_IN reservations can be checked out.");
            }

            loadReservations();

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // Get selected reservation ID
    private int getSelectedReservationId() {

        int selectedRow = reservationTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a reservation first.");
            return -1;
        }

        selectedRow =
                reservationTable.convertRowIndexToModel(selectedRow);

        return (int) tableModel.getValueAt(selectedRow, 0);
    }

    // Load reservations
    private void loadReservations() {

        tableModel.setRowCount(0);

        try {

            List<Reservation> reservations =
                    reservationDAO.getAllReservations();

            for (Reservation reservation : reservations) {

                tableModel.addRow(new Object[]{
                        reservation.getReservationId(),
                        reservation.getBookingReference(),
                        reservation.getCustomerId(),
                        reservation.getRoomId(),
                        reservation.getCheckIn(),
                        reservation.getCheckOut(),
                        reservation.getTotalAmount(),
                        reservation.getStatus()
                });
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // Display error message
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
