# Hotel Reservation Management System

A desktop-based Hotel Reservation Management System developed using Core Java, Java Swing and MySQL. The application helps hotel staff manage customers, rooms, reservations, payments, and guest check-in/check-out operations.

## Features

- **Customer Management:** Add, view, update and delete customer details.
- **Room Management:** Manage room information, room types, pricing and availability.
- **Reservation Management:** Create reservations, calculate booking amounts and cancel bookings.
- **Payment Management:** Record payments using Cash, Card or UPI.
- **Check-In / Check-Out:** Manage guest check-in and check-out status.

## Technologies Used

- Java 19
- Java Swing
- JDBC
- MySQL 8.0
- Maven
- Visual Studio Code

## Project Structure

```text
src/main/java/com/hotel/
├── dao/
├── model/
├── service/
├── ui/
├── util/
└── Main.java
```

## Database Setup

1. Install MySQL Server.
2. Create a database named `hotel_reservation_db`.
3. Execute the project's SQL schema script.
4. Configure your database connection in `DBConnection.java`.
5. Set the `DB_PASSWORD` environment variable with your MySQL password.

## How to Run

Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

Navigate to the project directory:

```bash
cd HotelReservationSystem
```

Compile the project:

```bash
mvn clean compile
```

Run the application:

```bash
mvn exec:java
```



Madegowda N

Computer Science and Engineering Graduate
