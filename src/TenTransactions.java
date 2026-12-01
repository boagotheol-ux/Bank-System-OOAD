
import Database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TenTransactions {

    public static void main(String[] args) {

        String[] accountNumbers = {
                "ACC001", "ACC002", "ACC003", "ACC004", "ACC005",
                "ACC006", "ACC007", "ACC008", "ACC009", "ACC010"
        };

        double[] amounts = {
                1000, 2500, 3000, 1500, 5000,
                4000, 2000, 6000, 3500, 1200
        };

        String checkSQL =
                "SELECT account_number FROM accounts WHERE account_number = ?";

        String duplicateSQL = """
            SELECT transaction_id FROM transactions
            WHERE account_number = ? AND transaction_type = 'OPENING'
            """;

        String insertSQL = """
            INSERT INTO transactions
            (account_number, transaction_type, amount, transaction_date)
            VALUES (?, ?, ?, datetime('now'))
            """;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                for (int i = 0; i < 10; i++) {

                    // Check that the account exists
                    try (PreparedStatement check =
                                 connection.prepareStatement(checkSQL)) {

                        check.setString(1, accountNumbers[i]);

                        try (ResultSet result = check.executeQuery()) {

                            if (!result.next()) {
                                System.out.println(
                                        accountNumbers[i] + " does not exist. Skipped."
                                );
                                continue;
                            }
                        }
                    }

                    // Avoid duplicate opening transactions
                    try (PreparedStatement duplicate =
                                 connection.prepareStatement(duplicateSQL)) {

                        duplicate.setString(1, accountNumbers[i]);

                        try (ResultSet result = duplicate.executeQuery()) {

                            if (result.next()) {
                                System.out.println(
                                        "Opening transaction for " +
                                                accountNumbers[i] + " already exists. Skipped."
                                );
                                continue;
                            }
                        }
                    }

                    // Record opening transaction
                    try (PreparedStatement insert =
                                 connection.prepareStatement(insertSQL)) {

                        insert.setString(1, accountNumbers[i]);
                        insert.setString(2, "OPENING");
                        insert.setDouble(3, amounts[i]);

                        insert.executeUpdate();

                        System.out.println(
                                "Opening transaction created for " +
                                        accountNumbers[i]
                        );
                    }
                }

                connection.commit();

                System.out.println("\nOpening transactions completed!");

            } catch (Exception e) {

                connection.rollback();
                throw e;
            }

        } catch (Exception e) {

            System.out.println("Transaction creation failed.");
            e.printStackTrace();
        }
    }
}

