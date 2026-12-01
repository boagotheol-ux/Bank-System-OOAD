
package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountDAO {

    // CREATE: Add a bank account
    public boolean addAccount(String accountNumber, int customerId,
                              String accountType, double balance,
                              String branch) {

        String sql = """
            INSERT INTO accounts
            (account_number, customer_id, account_type, balance, branch)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setInt(2, customerId);
            statement.setString(3, accountType);
            statement.setDouble(4, balance);
            statement.setString(5, branch);

            statement.executeUpdate();

            System.out.println("Account created successfully!");
            return true;

        } catch (SQLException e) {
            System.out.println("Failed to create account.");
            e.printStackTrace();
            return false;
        }
    }

    // READ: View all bank accounts
    public void viewAllAccounts() {

        String sql = "SELECT * FROM accounts";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            System.out.println("\n===== BANK ACCOUNTS =====");

            while (result.next()) {

                System.out.println("Account Number: " +
                        result.getString("account_number"));

                System.out.println("Customer ID: " +
                        result.getInt("customer_id"));

                System.out.println("Account Type: " +
                        result.getString("account_type"));

                System.out.println("Balance: BWP " +
                        result.getDouble("balance"));

                System.out.println("Branch: " +
                        result.getString("branch"));

                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve accounts.");
            e.printStackTrace();
        }
    }

    // UPDATE: Change account details
    public boolean updateAccount(String accountNumber, String accountType,
                                 double balance, String branch) {

        String sql = """
            UPDATE accounts
            SET account_type = ?, balance = ?, branch = ?
            WHERE account_number = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountType);
            statement.setDouble(2, balance);
            statement.setString(3, branch);
            statement.setString(4, accountNumber);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Account updated successfully!");
                return true;
            } else {
                System.out.println("Account not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Failed to update account.");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE: Remove a bank account
    public boolean deleteAccount(String accountNumber) {

        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Account deleted successfully!");
                return true;
            } else {
                System.out.println("Account not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Failed to delete account. Check whether it has transactions."
            );
            e.printStackTrace();
            return false;
        }
    }
}
