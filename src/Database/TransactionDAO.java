
package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class TransactionDAO {

    // CREATE: Record a transaction
    public boolean addTransaction(String accountNumber,
                                  String transactionType,
                                  double amount) {

        String sql = """
            INSERT INTO transactions
            (account_number, transaction_type, amount, transaction_date)
            VALUES (?, ?, ?, ?)
            """;

        if (amount <= 0) {
            System.out.println("Transaction amount must be positive.");
            return false;
        }

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, transactionType);
            statement.setDouble(3, amount);
            statement.setString(4, LocalDateTime.now().toString());

            statement.executeUpdate();

            System.out.println("Transaction recorded successfully!");
            return true;

        } catch (SQLException e) {
            System.out.println("Failed to record transaction.");
            e.printStackTrace();
            return false;
        }
    }

    // READ: View all transactions
    public void viewAllTransactions() {

        String sql = "SELECT * FROM transactions ORDER BY transaction_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            System.out.println("\n===== TRANSACTION RECORDS =====");

            while (result.next()) {

                System.out.println("Transaction ID: " +
                        result.getInt("transaction_id"));

                System.out.println("Account Number: " +
                        result.getString("account_number"));

                System.out.println("Transaction Type: " +
                        result.getString("transaction_type"));

                System.out.println("Amount: BWP " +
                        result.getDouble("amount"));

                System.out.println("Date: " +
                        result.getString("transaction_date"));

                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve transactions.");
            e.printStackTrace();
        }
    }

    // READ: View transactions for one account
    public void viewTransactionsByAccount(String accountNumber) {

        String sql = """
            SELECT * FROM transactions
            WHERE account_number = ?
            ORDER BY transaction_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {

                System.out.println("\n===== ACCOUNT TRANSACTIONS =====");

                while (result.next()) {

                    System.out.println("Transaction ID: " +
                            result.getInt("transaction_id"));

                    System.out.println("Type: " +
                            result.getString("transaction_type"));

                    System.out.println("Amount: BWP " +
                            result.getDouble("amount"));

                    System.out.println("Date: " +
                            result.getString("transaction_date"));

                    System.out.println("-------------------------");
                }
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve account transactions.");
            e.printStackTrace();
        }
    }

    // UPDATE: Change transaction details
    public boolean updateTransaction(int transactionId,
                                     String transactionType,
                                     double amount) {

        if (amount <= 0) {
            System.out.println("Transaction amount must be positive.");
            return false;
        }

        String sql = """
            UPDATE transactions
            SET transaction_type = ?, amount = ?
            WHERE transaction_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transactionType);
            statement.setDouble(2, amount);
            statement.setInt(3, transactionId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Transaction updated successfully!");
                return true;
            } else {
                System.out.println("Transaction not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Failed to update transaction.");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE: Remove a transaction
    public boolean deleteTransaction(int transactionId) {

        String sql = "DELETE FROM transactions WHERE transaction_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transactionId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Transaction deleted successfully!");
                return true;
            } else {
                System.out.println("Transaction not found.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Failed to delete transaction.");
            e.printStackTrace();
            return false;
        }
    }
}
