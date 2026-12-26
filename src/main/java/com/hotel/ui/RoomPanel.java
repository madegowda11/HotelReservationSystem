
package com.hotel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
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

import com.hotel.dao.RoomDAO;
import com.hotel.model.Room;
import com.hotel.util.TableStyler;

public class RoomPanel extends JPanel {

    private JTextField idField;
    private JTextField roomNumberField;
    private JComboBox<String> roomTypeCombo;
    private JTextField priceField;
    private JTextField capacityField;
    private JComboBox<String> statusCombo;

    private JTable roomTable;
    private DefaultTableModel tableModel;

    private RoomDAO roomDAO;

    public RoomPanel() {

        roomDAO = new RoomDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        // Room form
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 12, 12));

        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                "Room Details"
        ));

        idField = new JTextField();
        idField.setEditable(false);

        roomNumberField = new JTextField();

        roomTypeCombo = new JComboBox<>(
                new String[]{"Single", "Double", "Deluxe", "Suite"}
        );

        priceField = new JTextField();
        capacityField = new JTextField();

        statusCombo = new JComboBox<>(
                new String[]{"AVAILABLE", "MAINTENANCE"}
        );

        formPanel.add(new JLabel("Room ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Room Number:"));
        formPanel.add(roomNumberField);

        formPanel.add(new JLabel("Room Type:"));
        formPanel.add(roomTypeCombo);

        formPanel.add(new JLabel("Price Per Night (₹):"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Capacity:"));
        formPanel.add(capacityField);

        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(new Color(245, 247, 250));

        JButton addButton = new JButton("Add Room");
        JButton updateButton = new JButton("Update Room");
        JButton deleteButton = new JButton("Delete Room");
        JButton clearButton = new JButton("Clear");

        styleButton(addButton);
        styleButton(updateButton);
        styleButton(deleteButton);
        styleButton(clearButton);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Room table
        tableModel = new DefaultTableModel(
                new String[]{
                        "ID", "Room Number", "Room Type",
                        "Price", "Capacity", "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        roomTable = new JTable(tableModel);
        TableStyler.styleTable(roomTable);

        JScrollPane scrollPane = new JScrollPane(roomTable);

        scrollPane.setBorder(BorderFactory.createTitledBorder(
                "Room Inventory"
        ));

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addRoom());
        updateButton.addActionListener(e -> updateRoom());
        deleteButton.addActionListener(e -> deleteRoom());
        clearButton.addActionListener(e -> clearFields());

        // Select room from table
        roomTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = roomTable.getSelectedRow();

                if (row != -1) {

                    row = roomTable.convertRowIndexToModel(row);

                    idField.setText(
                            tableModel.getValueAt(row, 0).toString()
                    );

                    roomNumberField.setText(
                            tableModel.getValueAt(row, 1).toString()
                    );

                    roomTypeCombo.setSelectedItem(
                            tableModel.getValueAt(row, 2).toString()
                    );

                    priceField.setText(
                            tableModel.getValueAt(row, 3).toString()
                    );

                    capacityField.setText(
                            tableModel.getValueAt(row, 4).toString()
                    );

                    statusCombo.setSelectedItem(
                            tableModel.getValueAt(row, 5).toString()
                    );
                }
            }
        });

        loadRooms();
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(30, 55, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Load all rooms
    private void loadRooms() {

        tableModel.setRowCount(0);

        List<Room> rooms = roomDAO.getAllRooms();

        for (Room room : rooms) {

            tableModel.addRow(new Object[]{
                    room.getRoomId(),
                    room.getRoomNumber(),
                    room.getRoomType(),
                    room.getPricePerNight(),
                    room.getCapacity(),
                    room.getStatus()
            });
        }
    }

    // Add room
    private void addRoom() {

        if (!validateFields()) {
            return;
        }

        Room room = getRoomFromForm();

        if (roomDAO.addRoom(room)) {

            JOptionPane.showMessageDialog(
                    this, "Room added successfully!");

            clearFields();
            loadRooms();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add room. Check duplicate room number.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update room
    private void updateRoom() {

        if (idField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Select a room first!");

            return;
        }

        if (!validateFields()) {
            return;
        }

        Room room = getRoomFromForm();
        room.setRoomId(Integer.parseInt(idField.getText()));

        if (roomDAO.updateRoom(room)) {

            JOptionPane.showMessageDialog(
                    this, "Room updated successfully!");

            clearFields();
            loadRooms();

        } else {

            JOptionPane.showMessageDialog(
                    this, "Room update failed!");
        }
    }

    // Delete room
    private void deleteRoom() {

        if (idField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Select a room first!");

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this room?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            int roomId = Integer.parseInt(idField.getText());

            if (roomDAO.deleteRoom(roomId)) {

                JOptionPane.showMessageDialog(
                        this, "Room deleted successfully!");

                clearFields();
                loadRooms();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Delete failed. Room may have existing reservations."
                );
            }
        }
    }

    // Get room details from form
    private Room getRoomFromForm() {

        return new Room(
                roomNumberField.getText().trim(),
                roomTypeCombo.getSelectedItem().toString(),
                new BigDecimal(priceField.getText().trim()),
                Integer.parseInt(capacityField.getText().trim()),
                statusCombo.getSelectedItem().toString()
        );
    }

    // Validate room fields
    private boolean validateFields() {

        try {

            if (roomNumberField.getText().trim().isEmpty()
                    || priceField.getText().trim().isEmpty()
                    || capacityField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "Please fill all fields!");

                return false;
            }

            BigDecimal price =
                    new BigDecimal(priceField.getText().trim());

            int capacity =
                    Integer.parseInt(capacityField.getText().trim());

            if (price.compareTo(BigDecimal.ZERO) <= 0) {

                JOptionPane.showMessageDialog(
                        this, "Price must be greater than zero!");

                return false;
            }

            if (capacity <= 0) {

                JOptionPane.showMessageDialog(
                        this, "Capacity must be greater than zero!");

                return false;
            }

            return true;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid price and capacity!",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // Clear form
    private void clearFields() {

        idField.setText("");
        roomNumberField.setText("");
        roomTypeCombo.setSelectedIndex(0);
        priceField.setText("");
        capacityField.setText("");
        statusCombo.setSelectedIndex(0);

        roomTable.clearSelection();
    }
}
