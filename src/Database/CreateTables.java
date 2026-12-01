package Database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class CreateTables {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            // Enable foreign key support
            statement.execute("PRAGMA foreign_keys = ON");

            // Customers table
            String customers = """
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    surname TEXT NOT NULL,
                    address TEXT,
                    customer_type TEXT NOT NULL
                )
                """;

            // Accounts table
            String accounts = """
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    customer_id INTEGER NOT NULL,
                    account_type TEXT NOT NULL,
                    balance REAL NOT NULL DEFAULT 0,
                    branch TEXT,
                    employment_company TEXT,
                    company_address TEXT,
                    FOREIGN KEY (customer_id)
                    REFERENCES customers(customer_id)
                )
                """;

            // Transactions table
            String transactions = """
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    account_number TEXT NOT NULL,
                    transaction_type TEXT NOT NULL,
                    amount REAL NOT NULL,
                    transaction_date TEXT NOT NULL,
                    FOREIGN KEY (account_number)
                    REFERENCES accounts(account_number)
                )
                """;

            statement.execute(customers);
            statement.execute(accounts);
            statement.execute(transactions);

            System.out.println("All database tables created successfully!");

        } catch (SQLException e) {
            System.out.println("Table creation failed!");
            e.printStackTrace();
        }
    }
}
