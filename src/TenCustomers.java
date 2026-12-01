
import Database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TenCustomers {

    public static void main(String[] args) {

        String[] firstNames = {
                "James", "Mary", "Peter", "Sarah", "David",
                "Grace", "Michael", "Linda", "Daniel", "Anna"
        };

        String[] surnames = {
                "Smith", "Jones", "Brown", "Molefe", "Johnson",
                "Williams", "Thomas", "Wilson", "Dube", "Taylor"
        };

        String sql = """
            INSERT INTO customers
            (first_name, surname, address, customer_type)
            VALUES (?, ?, ?, ?)
            """;

        String checkSQL = """
            SELECT customer_id FROM customers
            WHERE first_name = ? AND surname = ?
            """;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                for (int i = 0; i < 10; i++) {

                    // Check if customer already exists
                    try (PreparedStatement check =
                                 connection.prepareStatement(checkSQL)) {

                        check.setString(1, firstNames[i]);
                        check.setString(2, surnames[i]);

                        try (ResultSet result = check.executeQuery()) {
                            if (result.next()) {
                                System.out.println(
                                        firstNames[i] + " already exists. Skipped."
                                );
                                continue;
                            }
                        }
                    }

                    // Insert customer
                    try (PreparedStatement statement =
                                 connection.prepareStatement(sql)) {

                        statement.setString(1, firstNames[i]);
                        statement.setString(2, surnames[i]);
                        statement.setString(3, "Gaborone, Botswana");
                        statement.setString(4, "Individual");

                        statement.executeUpdate();

                        System.out.println(
                                firstNames[i] + " " + surnames[i] +
                                        " registered successfully!"
                        );
                    }
                }

                connection.commit();

                System.out.println("\nCustomer registration completed!");

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Customer registration failed.");
            e.printStackTrace();
        }
    }
}

