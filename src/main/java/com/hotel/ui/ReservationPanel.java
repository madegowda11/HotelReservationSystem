
package com.hotel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.hotel.dao.CustomerDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Customer;
import com.hotel.model.Reservation;
import com.hotel.model.Room;
import com.hotel.service.BookingService;
import com.hotel.util.TableStyler;

public class ReservationPanel extends JPanel {

    private JComboBox<Customer> customerCombo;
    private JComboBox<Room> roomCombo;

    private JTextField checkInField;
    private JTextField checkOutField;
    private JTextField totalAmountField;

    private JTable reservationTable;
    private DefaultTableModel tableModel;

    private CustomerDAO customerDAO;
    private RoomDAO roomDAO;
    private ReservationDAO reservationDAO;
    private BookingService bookingService;

    public ReservationPanel() {

        customerDAO = new CustomerDAO();
        roomDAO = new RoomDAO();
        reservationDAO = new ReservationDAO();
        bookingService = new BookingService();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        // Booking form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 12, 12));

        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                "Reservation Details"
        ));

        customerCombo = new JComboBox<>();
        roomCombo = new JComboBox<>();

        checkInField = new JTextField();
        checkOutField = new JTextField();

        totalAmountField = new JTextField();
        totalAmountField.setEditable(false);

        formPanel.add(new JLabel("Select Customer:"));
        formPanel.add(customerCombo);

        formPanel.add(new JLabel("Select Room:"));
        formPanel.add(roomCombo);

        formPanel.add(new JLabel("Check-in (YYYY-MM-DD):"));
        formPanel.add(checkInField);

        formPanel.add(new JLabel("Check-out (YYYY-MM-DD):"));
        formPanel.add(checkOutField);

        formPanel.add(new JLabel("Total Amount:"));
        formPanel.add(totalAmountField);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.setBackground(new Color(245, 247, 250));

        JButton calculateButton = new JButton("Calculate Amount");
        JButton bookButton = new JButton("Book Room");
        JButton cancelButton = new JButton("Cancel Reservation");
        JButton refreshButton = new JButton("Refresh");

        styleButton(calculateButton);
        styleButton(bookButton);
        styleButton(cancelButton);
        styleButton(refreshButton);

        buttonPanel.add(calculateButton);
        buttonPanel.add(bookButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(refreshButton);

        // Reservation table
        tableModel = new DefaultTableModel(
                new String[]{
                        "ID",
                        "Booking Reference",
                        "Customer ID",
                        "Room ID",
                        "Check-in",
                        "Check-out",
                        "Amount",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reservationTable = new JTable(tableModel);
        TableStyler.styleTable(reservationTable);

        JScrollPane scrollPane = new JScrollPane(reservationTable);

        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Reservation History"
        ));

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        calculateButton.addActionListener(e -> calculateAmount());
        bookButton.addActionListener(e -> bookRoom());
        cancelButton.addActionListener(e -> cancelReservation());
        refreshButton.addActionListener(e -> refreshData());

        loadCustomers();
        loadRooms();
        loadReservations();
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(30, 55, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Load customers
    private void loadCustomers() {

        customerCombo.removeAllItems();

        List<Customer> customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {
            customerCombo.addItem(customer);
        }
    }

    // Load available rooms
    private void loadRooms() {

        roomCombo.removeAllItems();

        List<Room> rooms = roomDAO.getAllRooms();

        for (Room room : rooms) {

            if ("AVAILABLE".equals(room.getStatus())) {
                roomCombo.addItem(room);
            }
        }
    }

    // Calculate amount
    private void calculateAmount() {

        try {

            Room room = (Room) roomCombo.getSelectedItem();

            if (room == null) {
                throw new IllegalArgumentException("Select a room.");
            }

            LocalDate checkIn =
                    LocalDate.parse(checkInField.getText().trim());

            LocalDate checkOut =
                    LocalDate.parse(checkOutField.getText().trim());

            BigDecimal amount = bookingService.calculateTotalAmount(
                    room.getPricePerNight(),
                    checkIn,
                    checkOut
            );

            totalAmountField.setText(amount.toPlainString());

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Booking Validation",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Book room
    private void bookRoom() {

        try {

            Customer customer =
                    (Customer) customerCombo.getSelectedItem();

            Room room =
                    (Room) roomCombo.getSelectedItem();

            if (customer == null || room == null) {
                throw new IllegalArgumentException(
                        "Select customer and room."
                );
            }

            LocalDate checkIn =
                    LocalDate.parse(checkInField.getText().trim());

            LocalDate checkOut =
                    LocalDate.parse(checkOutField.getText().trim());

            Reservation reservation = bookingService.bookRoom(
                    customer.getCustomerId(),
                    room.getRoomId(),
                    checkIn,
                    checkOut
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Reservation created successfully!\n"
                            + "Booking Reference: "
                            + reservation.getBookingReference()
                            + "\nTotal Amount: ₹"
                            + reservation.getTotalAmount()
            );

            clearFields();
            refreshData();

        } catch (IllegalArgumentException | SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Booking Failed",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unexpected error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Cancel reservation
    private void cancelReservation() {

        int row = reservationTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a reservation first."
            );
            return;
        }

        row = reservationTable.convertRowIndexToModel(row);

        int reservationId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String status = tableModel.getValueAt(row, 7).toString();

        if (!"BOOKED".equals(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only BOOKED reservations can be cancelled."
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this reservation?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {

                boolean cancelled =
                        reservationDAO.cancelReservation(reservationId);

                if (cancelled) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Reservation cancelled successfully!"
                    );

                    refreshData();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Reservation cancellation failed."
                    );
                }

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database error: " + e.getMessage()
                );
            }
        }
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

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load reservations: " + e.getMessage()
            );
        }
    }

    // Refresh all data
    private void refreshData() {

        loadCustomers();
        loadRooms();
        loadReservations();
    }

    // Clear form
    private void clearFields() {

        checkInField.setText("");
        checkOutField.setText("");
        totalAmountField.setText("");
    }
}
