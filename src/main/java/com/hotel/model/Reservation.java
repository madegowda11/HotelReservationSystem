
package com.hotel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Reservation {

    private int reservationId;
    private String bookingReference;
    private int customerId;
    private int roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BigDecimal totalAmount;
    private String status;

    // Default constructor
    public Reservation() {
    }

    // Parameterized constructor
    public Reservation(
            String bookingReference,
            int customerId,
            int roomId,
            LocalDate checkIn,
            LocalDate checkOut,
            BigDecimal totalAmount,
            String status) {

        this.bookingReference = bookingReference;
        this.customerId = customerId;
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationId
                + ", Booking Reference: " + bookingReference
                + ", Customer ID: " + customerId
                + ", Room ID: " + roomId
                + ", Check-in: " + checkIn
                + ", Check-out: " + checkOut
                + ", Total Amount: " + totalAmount
                + ", Status: " + status;
    }
}
