
package com.hotel;

import com.hotel.dao.CustomerDAO;
import com.hotel.model.Customer;

public class CustomerTest {

    public static void main(String[] args) {

        Customer customer = new Customer(
            "Rahul Kumar",
            "rahul@gmail.com",
            "9876543210",
            "Bengaluru"
        );

        CustomerDAO customerDAO = new CustomerDAO();

        try {

            boolean result = customerDAO.addCustomer(customer);

            if (result) {
                System.out.println(
                    "Customer registered successfully!"
                );
            } else {
                System.out.println(
                    "Customer registration failed!"
                );
            }

        } catch (Exception e) {

            System.out.println(
                "Error while registering customer: " + e.getMessage()
            );
        }
    }
}
