
package com.hotel.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.hotel.model.Room;
import com.hotel.util.DBConnection;

public class RoomDAO {

    // 1. Add a new room
    public boolean addRoom(Room room) {

        String sql = """
                INSERT INTO rooms
                (room_number, room_type, price_per_night, capacity, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getRoomType());
            ps.setBigDecimal(3, room.getPricePerNight());
            ps.setInt(4, room.getCapacity());
            ps.setString(5, room.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Room registration error: " + e.getMessage());
            return false;
        }
    }

    // 2. View all rooms
    public List<Room> getAllRooms() {

        List<Room> rooms = new ArrayList<>();

        String sql = "SELECT * FROM rooms ORDER BY room_number";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                rooms.add(mapRoom(rs));
            }

        } catch (SQLException e) {
            System.out.println("Room fetch error: " + e.getMessage());
        }

        return rooms;
    }

    // 3. Search room by ID
    public Room getRoomById(int roomId) {

        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, roomId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRoom(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Room search error: " + e.getMessage());
        }

        return null;
    }

    // 4. Update room
    public boolean updateRoom(Room room) {

        String sql = """
                UPDATE rooms
                SET room_number = ?,
                    room_type = ?,
                    price_per_night = ?,
                    capacity = ?,
                    status = ?
                WHERE room_id = ?
                """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getRoomType());
            ps.setBigDecimal(3, room.getPricePerNight());
            ps.setInt(4, room.getCapacity());
            ps.setString(5, room.getStatus());
            ps.setInt(6, room.getRoomId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Room update error: " + e.getMessage());
            return false;
        }
    }

    // 5. Delete room
    public boolean deleteRoom(int roomId) {

        String sql = "DELETE FROM rooms WHERE room_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, roomId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Room deletion error: " + e.getMessage());
            return false;
        }
    }

    // Common method to map ResultSet to Room object
    private Room mapRoom(ResultSet rs) throws SQLException {

        Room room = new Room();

        room.setRoomId(rs.getInt("room_id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setRoomType(rs.getString("room_type"));
        room.setPricePerNight(rs.getBigDecimal("price_per_night"));
        room.setCapacity(rs.getInt("capacity"));
        room.setStatus(rs.getString("status"));

        return room;
    }
}
