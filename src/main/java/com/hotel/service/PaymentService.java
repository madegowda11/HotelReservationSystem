
package com.hotel.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.hotel.dao.PaymentDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.model.Payment;
import com.hotel.model.Reservation;

public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final ReservationDAO reservationDAO;

    private static final Set<String> VALID_PAYMENT_METHODS =
            Set.of("CASH", "CARD", "UPI");

    public PaymentService() {
        paymentDAO = new PaymentDAO();
        reservationDAO = new ReservationDAO();
    }

    // Record a payment after confirming that payment was received
    public int recordPayment(
            int reservationId,
            BigDecimal amount,
            String paymentMethod) throws SQLException {

        if (reservationId <= 0) {
            throw new IllegalArgumentException("Invalid reservation ID.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        if (paymentMethod == null ||
                !VALID_PAYMENT_METHODS.contains(paymentMethod)) {
            throw new IllegalArgumentException("Invalid payment method.");
        }

        List<Reservation> reservations =
                reservationDAO.getAllReservations();

        Reservation selectedReservation = reservations.stream()
                .filter(r -> r.getReservationId() == reservationId)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Reservation not found."));

        if ("CANCELLED".equals(selectedReservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot record payment for a cancelled reservation.");
        }

        if (amount.compareTo(selectedReservation.getTotalAmount()) > 0) {
            throw new IllegalArgumentException(
                    "Payment cannot exceed the reservation amount.");
        }

        Payment payment = new Payment(
                reservationId,
                amount,
                paymentMethod,
                "SUCCESS"
        );

        return paymentDAO.addPayment(payment);
    }

    // Retrieve all payments
    public List<Payment> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }

    // Retrieve payments for one reservation
    public List<Payment> getPaymentsByReservationId(int reservationId)
            throws SQLException {

        if (reservationId <= 0) {
            throw new IllegalArgumentException("Invalid reservation ID.");
        }

        return paymentDAO.getPaymentsByReservationId(reservationId);
    }
}
