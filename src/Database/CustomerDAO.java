
package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    // CREATE: Add a new customer
    public boolean addCustomer(String firstName, String surname,
                               String address, String customerType) {

        String sql = """
            INSERT INTO customers
            (first_name, surname, address, customer_type)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, surname);
            statement.setString(3, address);
            statement.setString(4, customerType);

            statement.executeUpdate();

            System.out.println("Customer saved successfully!");
            return true;

        } catch (SQLException e) {
            System.out.println("Failed to save customer.");
            e.printStackTrace();
            return false;
        }
    }

    // READ: View all customers
    public void viewAllCustomers() {

        String sql = "SELECT * FROM customers";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            System.out.println("\n===== CUSTOMER RECORDS =====");

            while (result.next()) {

                System.out.println("Customer ID: " +
                        result.getInt("customer_id"));

                System.out.println("First Name: " +
                        result.getString("first_name"));

                System.out.println("Surname: " +
                        result.getString("surname"));

                System.out.println("Address: " +
                        result.getString("address"));

                System.out.println("Customer Type: " +
                        result.getString("customer_type"));

                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve customers.");
            e.printStackTrace();
        }
    }

    // UPDATE: Change customer details
    public boolean updateCustomer(int customerId, String firstName,
                                  String surname, String address,
                                  String customerType) {

        String sql = """
            UPDATE customers
            SET first_name = ?, surname = ?,
                address = ?, customer_type = ?
            WHERE customer_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, firstName);
            statement.setString(2, surname);
            statement.setString(3, address);
            statement.setString(4, customerType);
            statement.setInt(5, customerId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Customer updated successfully!");
                return true;
            } else {
                System.out.println("Customer not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Failed to update customer.");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE: Remove a customer
    public boolean deleteCustomer(int customerId) {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Customer deleted successfully!");
                return true;
            } else {
                System.out.println("Customer not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Failed to delete customer. Check whether the customer has accounts."
            );
            e.printStackTrace();
            return false;
        }
    }
}
