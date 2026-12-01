package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class CreateDatabase {

    public static void main(String[] args) {

        String url = "jdbc:sqlite:banking.db";

        try (Connection connection =
                     DriverManager.getConnection(url)) {

            System.out.println(
                    "Banking database created successfully!"
            );

        } catch (SQLException e) {
            System.out.println("Database creation failed!");
            e.printStackTrace();
        }
    }
}
