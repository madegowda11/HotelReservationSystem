
package com.hotel.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.hotel.model.Reservation;
import com.hotel.util.DBConnection;

public class ReservationDAO {

    // 1. Create reservation
    public int createReservation(Reservation reservation)
            throws SQLException {

        String roomSql = """
                SELECT status
                FROM rooms
                WHERE room_id = ?
                FOR UPDATE
                """;

        String availabilitySql = """
                SELECT COUNT(*)
                FROM reservations
                WHERE room_id = ?
                  AND status IN ('BOOKED', 'CHECKED_IN')
                  AND check_in < ?
                  AND check_out > ?
                """;

        String insertSql = """
                INSERT INTO reservations
                (booking_reference, customer_id, room_id,
                 check_in, check_out, total_amount, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Lock room row
                try (PreparedStatement ps =
                        con.prepareStatement(roomSql)) {

                    ps.setInt(1, reservation.getRoomId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Room not found.");
                        }

                        if (!"AVAILABLE".equals(rs.getString("status"))) {
                            throw new SQLException(
                                "Room is under maintenance."
                            );
                        }
                    }
                }

                // Check date overlap
                try (PreparedStatement ps =
                        con.prepareStatement(availabilitySql)) {

                    ps.setInt(1, reservation.getRoomId());
                    ps.setDate(2, Date.valueOf(reservation.getCheckOut()));
                    ps.setDate(3, Date.valueOf(reservation.getCheckIn()));

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new SQLException(
                                "Room is already booked for these dates."
                            );
                        }
                    }
                }

                // Insert reservation
                try (PreparedStatement ps =
                        con.prepareStatement(
                            insertSql,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    ps.setString(1, reservation.getBookingReference());
                    ps.setInt(2, reservation.getCustomerId());
                    ps.setInt(3, reservation.getRoomId());
                    ps.setDate(4, Date.valueOf(reservation.getCheckIn()));
                    ps.setDate(5, Date.valueOf(reservation.getCheckOut()));
                    ps.setBigDecimal(6, reservation.getTotalAmount());
                    ps.setString(7, "BOOKED");

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (keys.next()) {

                            int id = keys.getInt(1);

                            reservation.setReservationId(id);
                            reservation.setStatus("BOOKED");

                            con.commit();

                            return id;
                        }
                    }
                }

                throw new SQLException(
                    "Unable to generate reservation ID."
                );

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    // 2. View all reservations
    public List<Reservation> getAllReservations()
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = """
                SELECT reservation_id, booking_reference,
                       customer_id, room_id, check_in,
                       check_out, total_amount, status
                FROM reservations
                ORDER BY reservation_id DESC
                """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Reservation reservation = new Reservation();

                reservation.setReservationId(rs.getInt("reservation_id"));
                reservation.setBookingReference(rs.getString("booking_reference"));
                reservation.setCustomerId(rs.getInt("customer_id"));
                reservation.setRoomId(rs.getInt("room_id"));
                reservation.setCheckIn(rs.getDate("check_in").toLocalDate());
                reservation.setCheckOut(rs.getDate("check_out").toLocalDate());
                reservation.setTotalAmount(rs.getBigDecimal("total_amount"));
                reservation.setStatus(rs.getString("status"));

                reservations.add(reservation);
            }
        }

        return reservations;
    }

    // 3. Cancel reservation
    public boolean cancelReservation(int reservationId)
            throws SQLException {

        String sql = """
                UPDATE reservations
                SET status = 'CANCELLED'
                WHERE reservation_id = ?
                  AND status = 'BOOKED'
                """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, reservationId);

            return ps.executeUpdate() > 0;
        }
    }

// Check in a guest
public boolean checkInReservation(int reservationId) throws SQLException {

    String sql = """
            UPDATE reservations
            SET status = 'CHECKED_IN'
            WHERE reservation_id = ?
            AND status = 'BOOKED'
            """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, reservationId);

        return statement.executeUpdate() > 0;
    }
}

// Check out a guest
public boolean checkOutReservation(int reservationId) throws SQLException {

    String sql = """
            UPDATE reservations
            SET status = 'CHECKED_OUT'
            WHERE reservation_id = ?
            AND status = 'CHECKED_IN'
            """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, reservationId);

        return statement.executeUpdate() > 0;
    }
}

}
