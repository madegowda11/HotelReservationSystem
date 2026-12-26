
package com.hotel;

import java.util.List;

import com.hotel.dao.CustomerDAO;
import com.hotel.model.Customer;

public class CustomerViewTest {

    public static void main(String[] args) {

        CustomerDAO dao = new CustomerDAO();

        // Display all customers
        List<Customer> customers = dao.getAllCustomers();

        System.out.println("----- CUSTOMER LIST -----");

        for (Customer customer : customers) {
            System.out.println(customer);
        }

        // Search customer by ID
        System.out.println("\n----- SEARCH CUSTOMER -----");

        Customer customer = dao.getCustomerById(1);

        if (customer != null) {
            System.out.println(customer);
        } else {
            System.out.println("Customer not found!");
        }
    }
}
