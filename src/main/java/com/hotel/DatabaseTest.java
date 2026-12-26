
package com.hotel;

import java.sql.Connection;
import java.sql.SQLException;

import com.hotel.util.DBConnection;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection()) {

            System.out.println("Database connected successfully!");
            System.out.println("Database: " + connection.getCatalog());

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();

        } finally {

            AbandonedConnectionCleanupThread.checkedShutdown();

        }
    }
}
