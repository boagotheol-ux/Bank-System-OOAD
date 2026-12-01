
import Database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class TenAccounts {

    public static void main(String[] args) {

        String[] firstNames = {
                "James", "Mary", "Peter", "Sarah", "David",
                "Grace", "Michael", "Linda", "Daniel", "Anna"
        };

        String[] surnames = {
                "Smith", "Jones", "Brown", "Molefe", "Johnson",
                "Williams", "Thomas", "Wilson", "Dube", "Taylor"
        };

        String[] accountTypes = {
                "Savings", "Investment", "Cheque", "Savings", "Investment",
                "Cheque", "Savings", "Investment", "Cheque", "Savings"
        };

        double[] balances = {
                1000, 2500, 3000, 1500, 5000,
                4000, 2000, 6000, 3500, 1200
        };

        String[] accountNumbers = {
                "ACC001", "ACC002", "ACC003", "ACC004", "ACC005",
                "ACC006", "ACC007", "ACC008", "ACC009", "ACC010"
        };

        String customerSQL =
                "SELECT customer_id FROM customers WHERE first_name = ? AND surname = ?";

        String checkSQL =
                "SELECT account_number FROM accounts WHERE account_number = ?";

        String insertSQL = """
            INSERT INTO accounts
            (account_number, customer_id, account_type, balance,
             branch, employment_company, company_address)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                for (int i = 0; i < 10; i++) {

                    int customerId = -1;

                    // Find the customer's ID
                    try (PreparedStatement customerStatement =
                                 connection.prepareStatement(customerSQL)) {

                        customerStatement.setString(1, firstNames[i]);
                        customerStatement.setString(2, surnames[i]);

                        try (ResultSet result =
                                     customerStatement.executeQuery()) {

                            if (result.next()) {
                                customerId = result.getInt("customer_id");
                            }
                        }
                    }

                    if (customerId == -1) {
                        System.out.println(
                                firstNames[i] + " " + surnames[i]
                                        + " not found. Register the customer first."
                        );
                        continue;
                    }

                    // Check whether the account already exists
                    try (PreparedStatement checkStatement =
                                 connection.prepareStatement(checkSQL)) {

                        checkStatement.setString(1, accountNumbers[i]);

                        try (ResultSet result =
                                     checkStatement.executeQuery()) {

                            if (result.next()) {
                                System.out.println(
                                        accountNumbers[i] + " already exists. Skipped."
                                );
                                continue;
                            }
                        }
                    }

                    // Insert the account
                    try (PreparedStatement insertStatement =
                                 connection.prepareStatement(insertSQL)) {

                        insertStatement.setString(1, accountNumbers[i]);
                        insertStatement.setInt(2, customerId);
                        insertStatement.setString(3, accountTypes[i]);
                        insertStatement.setDouble(4, balances[i]);
                        insertStatement.setString(5, "Gaborone Branch");

                        if (accountTypes[i].equals("Cheque")) {
                            insertStatement.setString(6, "ABC Company");
                            insertStatement.setString(7, "Gaborone, Botswana");
                        } else {
                            insertStatement.setNull(6, java.sql.Types.VARCHAR);
                            insertStatement.setNull(7, java.sql.Types.VARCHAR);
                        }

                        insertStatement.executeUpdate();

                        System.out.println(
                                accountNumbers[i] + " created successfully!"
                        );
                    }
                }

                connection.commit();

                System.out.println("\n10-account registration process completed!");

            } catch (Exception e) {

                connection.rollback();
                throw e;
            }

        } catch (Exception e) {

            System.out.println("Account registration failed.");
            e.printStackTrace();
        }
    }
}

