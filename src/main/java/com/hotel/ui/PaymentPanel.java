
package com.hotel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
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

import com.hotel.dao.ReservationDAO;
import com.hotel.model.Payment;
import com.hotel.model.Reservation;
import com.hotel.service.PaymentService;
import com.hotel.util.TableStyler;

public class PaymentPanel extends JPanel {

    private JComboBox<Reservation> reservationCombo;
    private JTextField amountField;
    private JComboBox<String> paymentMethodCombo;

    private JLabel bookingLabel;
    private JLabel totalLabel;

    private JTable paymentTable;
    private DefaultTableModel tableModel;

    private final PaymentService paymentService;
    private final ReservationDAO reservationDAO;

    public PaymentPanel() {

        paymentService = new PaymentService();
        reservationDAO = new ReservationDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadReservations();
        loadPayments();
    }

    // Create payment form
    private JPanel createFormPanel() {

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 12));

        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                "Record Payment"
        ));

        reservationCombo = new JComboBox<>();
        amountField = new JTextField();

        paymentMethodCombo = new JComboBox<>(
                new String[]{"CASH", "CARD", "UPI"}
        );

        bookingLabel = new JLabel("Select reservation");
        totalLabel = new JLabel("₹0.00");

        panel.add(new JLabel("Reservation:"));
        panel.add(reservationCombo);

        panel.add(new JLabel("Booking Reference:"));
        panel.add(bookingLabel);

        panel.add(new JLabel("Reservation Amount:"));
        panel.add(totalLabel);

        panel.add(new JLabel("Payment Amount:"));
        panel.add(amountField);

        panel.add(new JLabel("Payment Method:"));
        panel.add(paymentMethodCombo);

        reservationCombo.addActionListener(
                e -> updateReservationDetails()
        );

        JButton recordButton = new JButton("Record Payment");
        JButton refreshButton = new JButton("Refresh Payments");

        styleButton(recordButton);
        styleButton(refreshButton);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(new Color(245, 247, 250));

        buttonPanel.add(recordButton);
        buttonPanel.add(refreshButton);

        recordButton.addActionListener(e -> recordPayment());

        refreshButton.addActionListener(e -> {
            loadReservations();
            loadPayments();
        });

        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(new Color(245, 247, 250));

        container.add(panel, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);

        return container;
    }

    // Create payment history table
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBorder(BorderFactory.createTitledBorder(
                "Payment History"
        ));

        String[] columns = {
                "Payment ID",
                "Reservation ID",
                "Amount",
                "Payment Method",
                "Payment Status",
                "Payment Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);
        TableStyler.styleTable(paymentTable);

        panel.add(
                new JScrollPane(paymentTable),
                BorderLayout.CENTER
        );

        return panel;
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(30, 55, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Load reservations
    private void loadReservations() {

        reservationCombo.removeAllItems();

        try {

            List<Reservation> reservations =
                    reservationDAO.getAllReservations();

            for (Reservation reservation : reservations) {

                if (!"CANCELLED".equals(reservation.getStatus())) {
                    reservationCombo.addItem(reservation);
                }
            }

            updateReservationDetails();

        } catch (SQLException e) {

            showError("Unable to load reservations: " + e.getMessage());
        }
    }

    // Display selected reservation details
    private void updateReservationDetails() {

        Reservation reservation =
                (Reservation) reservationCombo.getSelectedItem();

        if (reservation == null) {

            bookingLabel.setText("No reservation selected");
            totalLabel.setText("₹0.00");

            return;
        }

        bookingLabel.setText(reservation.getBookingReference());

        totalLabel.setText(
                "₹" + reservation.getTotalAmount().toPlainString()
        );
    }

    // Record payment
    private void recordPayment() {

        Reservation reservation =
                (Reservation) reservationCombo.getSelectedItem();

        if (reservation == null) {

            showError("Please select a reservation.");
            return;
        }

        try {

            BigDecimal amount =
                    new BigDecimal(amountField.getText().trim());

            String method =
                    (String) paymentMethodCombo.getSelectedItem();

            int paymentId = paymentService.recordPayment(
                    reservation.getReservationId(),
                    amount,
                    method
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Payment recorded successfully!\nPayment ID: "
                            + paymentId,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            amountField.setText("");
            loadPayments();

        } catch (NumberFormatException e) {

            showError("Please enter a valid payment amount.");

        } catch (IllegalArgumentException | SQLException e) {

            showError(e.getMessage());
        }
    }

    // Load payment records
    private void loadPayments() {

        tableModel.setRowCount(0);

        try {

            List<Payment> payments =
                    paymentService.getAllPayments();

            for (Payment payment : payments) {

                tableModel.addRow(new Object[]{
                        payment.getPaymentId(),
                        payment.getReservationId(),
                        payment.getAmount(),
                        payment.getPaymentMethod(),
                        payment.getPaymentStatus(),
                        payment.getPaymentDate()
                });
            }

        } catch (SQLException e) {

            showError("Unable to load payments: " + e.getMessage());
        }
    }

    // Display error
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
