
package com.hotel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.hotel.model.Payment;
import com.hotel.util.DBConnection;

public class PaymentDAO {

    // Add a new payment record
    public int addPayment(Payment payment) throws SQLException {

        String sql = """
                INSERT INTO payments
                (reservation_id, amount, payment_method, payment_status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, payment.getReservationId());
            statement.setBigDecimal(2, payment.getAmount());
            statement.setString(3, payment.getPaymentMethod());
            statement.setString(4, payment.getPaymentStatus());

            int rows = statement.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Payment record could not be created.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Payment created, but payment ID was not returned.");
    }

    // Retrieve all payment records
    public List<Payment> getAllPayments() throws SQLException {

        List<Payment> payments = new ArrayList<>();

        String sql = """
                SELECT payment_id, reservation_id, amount,
                       payment_method, payment_status, payment_date
                FROM payments
                ORDER BY payment_id DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                payments.add(mapPayment(resultSet));
            }
        }

        return payments;
    }

    // Retrieve payments for a particular reservation
    public List<Payment> getPaymentsByReservationId(int reservationId)
            throws SQLException {

        List<Payment> payments = new ArrayList<>();

        String sql = """
                SELECT payment_id, reservation_id, amount,
                       payment_method, payment_status, payment_date
                FROM payments
                WHERE reservation_id = ?
                ORDER BY payment_id DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reservationId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapPayment(resultSet));
                }
            }
        }

        return payments;
    }

    // Update payment status
    public boolean updatePaymentStatus(int paymentId, String paymentStatus)
            throws SQLException {

        if (!List.of("PENDING", "SUCCESS", "FAILED", "REFUNDED")
                .contains(paymentStatus)) {
            throw new IllegalArgumentException("Invalid payment status.");
        }

        String sql = """
                UPDATE payments
                SET payment_status = ?
                WHERE payment_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, paymentStatus);
            statement.setInt(2, paymentId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database row into a Payment object
    private Payment mapPayment(ResultSet resultSet) throws SQLException {

        Payment payment = new Payment();

        payment.setPaymentId(resultSet.getInt("payment_id"));
        payment.setReservationId(resultSet.getInt("reservation_id"));
        payment.setAmount(resultSet.getBigDecimal("amount"));
        payment.setPaymentMethod(resultSet.getString("payment_method"));
        payment.setPaymentStatus(resultSet.getString("payment_status"));

        Timestamp timestamp = resultSet.getTimestamp("payment_date");

        if (timestamp != null) {
            payment.setPaymentDate(timestamp.toLocalDateTime());
        }

        return payment;
    }
}
