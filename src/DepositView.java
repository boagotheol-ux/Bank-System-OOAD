
import Database.DBConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;

public class DepositView {

    private Stage stage;

    public DepositView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("DEPOSIT MONEY");
        title.setFont(Font.font("Arial", 23));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        TextField accountField = new TextField();
        accountField.setPromptText("Enter account number");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter deposit amount (BWP)");

        Label message = new Label();

        Button depositButton = new Button("Deposit");
        Button backButton = new Button("Back to Dashboard");

        depositButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMaxWidth(Double.MAX_VALUE);

        depositButton.setOnAction(event -> {

            String accountNumber = accountField.getText().trim();

            try {
                double amount = Double.parseDouble(amountField.getText().trim());

                if (accountNumber.isEmpty() || amount <= 0) {
                    message.setText("Enter a valid account number and amount.");
                    return;
                }

                try (Connection connection = DBConnection.getConnection()) {

                    connection.setAutoCommit(false);

                    try {
                        String checkSQL =
                                "SELECT balance FROM accounts WHERE account_number = ?";

                        double oldBalance;

                        try (PreparedStatement check = connection.prepareStatement(checkSQL)) {
                            check.setString(1, accountNumber);

                            try (ResultSet result = check.executeQuery()) {
                                if (!result.next()) {
                                    message.setText("Account not found.");
                                    connection.rollback();
                                    return;
                                }

                                oldBalance = result.getDouble("balance");
                            }
                        }

                        String updateSQL =
                                "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

                        try (PreparedStatement update = connection.prepareStatement(updateSQL)) {
                            update.setDouble(1, amount);
                            update.setString(2, accountNumber);
                            update.executeUpdate();
                        }

                        String transactionSQL =
                                "INSERT INTO transactions " +
                                        "(account_number, transaction_type, amount, transaction_date) " +
                                        "VALUES (?, ?, ?, ?)";

                        try (PreparedStatement insert = connection.prepareStatement(transactionSQL)) {
                            insert.setString(1, accountNumber);
                            insert.setString(2, "DEPOSIT");
                            insert.setDouble(3, amount);
                            insert.setString(4, LocalDateTime.now().toString());
                            insert.executeUpdate();
                        }

                        connection.commit();

                        message.setText(
                                "Deposit successful! New balance: BWP " +
                                        String.format("%.2f", oldBalance + amount)
                        );

                        accountField.clear();
                        amountField.clear();

                    } catch (Exception e) {
                        connection.rollback();
                        throw e;
                    } finally {
                        connection.setAutoCommit(true);
                    }
                }

            } catch (NumberFormatException e) {
                message.setText("Please enter a valid numeric amount.");
            } catch (Exception e) {
                message.setText("Deposit failed: " + e.getMessage());
            }
        });

        backButton.setOnAction(event -> {
            new DashboardView(stage).show();
        });

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        layout.getChildren().addAll(
                title,
                new Label("Account Number"),
                accountField,
                new Label("Deposit Amount"),
                amountField,
                depositButton,
                backButton,
                message
        );

        Scene scene = new Scene(layout, 450, 500);

        stage.setTitle("Banking System - Deposit");
        stage.setScene(scene);
        stage.show();
    }
}

