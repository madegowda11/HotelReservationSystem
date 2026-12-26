
package com.hotel.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import com.hotel.dao.CustomerDAO;
import com.hotel.dao.ReservationDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Customer;
import com.hotel.model.Reservation;
import com.hotel.model.Room;

public class BookingService {

    private final CustomerDAO customerDAO;
    private final RoomDAO roomDAO;
    private final ReservationDAO reservationDAO;

    public BookingService() {
        customerDAO = new CustomerDAO();
        roomDAO = new RoomDAO();
        reservationDAO = new ReservationDAO();
    }

    // Create a new reservation
    public Reservation bookRoom(
            int customerId,
            int roomId,
            LocalDate checkIn,
            LocalDate checkOut) throws SQLException {

        // 1. Validate dates
        validateDates(checkIn, checkOut);

        // 2. Verify customer
        Customer customer = customerDAO.getCustomerById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        // 3. Verify room
        Room room = roomDAO.getRoomById(roomId);

        if (room == null) {
            throw new IllegalArgumentException("Room not found.");
        }

        if (!"AVAILABLE".equals(room.getStatus())) {
            throw new IllegalArgumentException(
                "Selected room is under maintenance."
            );
        }

        // 4. Calculate total amount
        BigDecimal totalAmount = calculateTotalAmount(
            room.getPricePerNight(),
            checkIn,
            checkOut
        );

        // 5. Generate unique booking reference
        String bookingReference =
            "HTL-" + UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();

        // 6. Create reservation object
        Reservation reservation = new Reservation(
            bookingReference,
            customerId,
            roomId,
            checkIn,
            checkOut,
            totalAmount,
            "BOOKED"
        );

        // 7. Save reservation transactionally
        int reservationId =
            reservationDAO.createReservation(reservation);

        if (reservationId <= 0) {
            throw new SQLException("Booking failed.");
        }

        return reservation;
    }

    // Validate dates
    private void validateDates(
            LocalDate checkIn,
            LocalDate checkOut) {

        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException(
                "Select check-in and check-out dates."
            );
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Check-in cannot be in the past."
            );
        }

        if (!checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException(
                "Check-out must be after check-in."
            );
        }
    }

    // Calculate reservation amount
    public BigDecimal calculateTotalAmount(
            BigDecimal pricePerNight,
            LocalDate checkIn,
            LocalDate checkOut) {

        validateDates(checkIn, checkOut);

        long nights = ChronoUnit.DAYS.between(
            checkIn, checkOut
        );

        return pricePerNight.multiply(
            BigDecimal.valueOf(nights)
        );
    }
}
