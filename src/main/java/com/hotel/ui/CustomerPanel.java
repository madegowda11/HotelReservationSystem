
package com.hotel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.hotel.dao.CustomerDAO;
import com.hotel.model.Customer;
import com.hotel.util.TableStyler;

public class CustomerPanel extends JPanel {

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField addressField;

    private JTable customerTable;
    private DefaultTableModel tableModel;

    private CustomerDAO customerDAO;

    public CustomerPanel() {

        customerDAO = new CustomerDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 247, 250));

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 12, 12));

        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 225)),
                "Customer Details"
        ));

        idField = new JTextField();
        idField.setEditable(false);

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        addressField = new JTextField();

        formPanel.add(new JLabel("Customer ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Customer");
        JButton updateButton = new JButton("Update Customer");
        JButton deleteButton = new JButton("Delete Customer");
        JButton clearButton = new JButton("Clear");

        styleButton(addButton);
        styleButton(updateButton);
        styleButton(deleteButton);
        styleButton(clearButton);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Table
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone", "Address"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        TableStyler.styleTable(customerTable);

        JScrollPane scrollPane = new JScrollPane(customerTable);

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout(10, 15));
        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearFields());

        // Select table row
        customerTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = customerTable.getSelectedRow();

                if (row != -1) {

                    row = customerTable.convertRowIndexToModel(row);

                    idField.setText(tableModel.getValueAt(row, 0).toString());
                    nameField.setText(tableModel.getValueAt(row, 1).toString());
                    emailField.setText(tableModel.getValueAt(row, 2).toString());
                    phoneField.setText(tableModel.getValueAt(row, 3).toString());
                    addressField.setText(tableModel.getValueAt(row, 4).toString());
                }
            }
        });

        loadCustomers();
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBackground(new Color(30, 55, 90));
        button.setForeground(Color.WHITE);
    }

    // Load customers into table
    private void loadCustomers() {

        tableModel.setRowCount(0);

        List<Customer> customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {

            tableModel.addRow(new Object[]{
                customer.getCustomerId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress()
            });
        }
    }

    // Add customer
    private void addCustomer() {

        if (!validateFields()) {
            return;
        }

        Customer customer = new Customer(
            nameField.getText().trim(),
            emailField.getText().trim(),
            phoneField.getText().trim(),
            addressField.getText().trim()
        );

        if (customerDAO.addCustomer(customer)) {

            JOptionPane.showMessageDialog(this, "Customer added successfully!");
            clearFields();
            loadCustomers();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Unable to add customer. Check duplicate email or phone.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update customer
    private void updateCustomer() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a customer first!");
            return;
        }

        if (!validateFields()) {
            return;
        }

        Customer customer = new Customer(
            nameField.getText().trim(),
            emailField.getText().trim(),
            phoneField.getText().trim(),
            addressField.getText().trim()
        );

        customer.setCustomerId(Integer.parseInt(idField.getText()));

        if (customerDAO.updateCustomer(customer)) {

            JOptionPane.showMessageDialog(this, "Customer updated successfully!");
            clearFields();
            loadCustomers();

        } else {

            JOptionPane.showMessageDialog(this, "Customer update failed!");
        }
    }

    // Delete customer
    private void deleteCustomer() {

        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a customer first!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this customer?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            int customerId = Integer.parseInt(idField.getText());

            if (customerDAO.deleteCustomer(customerId)) {

                JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
                clearFields();
                loadCustomers();

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Delete failed. Customer may have existing reservations."
                );
            }
        }
    }

    // Validate form
    private boolean validateFields() {

        if (nameField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()
                || phoneField.getText().trim().isEmpty()
                || addressField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return false;
        }

        if (!emailField.getText().trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email!");
            return false;
        }

        if (!phoneField.getText().trim().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid 10-digit phone number!");
            return false;
        }

        return true;
    }

    // Clear form
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");

        customerTable.clearSelection();
    }
}
