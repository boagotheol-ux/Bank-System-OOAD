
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

public class WithdrawView {

    private Stage stage;

    public WithdrawView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("WITHDRAW MONEY");
        title.setFont(Font.font("Arial", 23));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        TextField accountField = new TextField();
        accountField.setPromptText("Enter account number");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter withdrawal amount (BWP)");

        Label message = new Label();

        Button withdrawButton = new Button("Withdraw");
        Button backButton = new Button("Back to Dashboard");

        withdrawButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMaxWidth(Double.MAX_VALUE);

        withdrawButton.setOnAction(event -> {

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
                                "SELECT balance, account_type FROM accounts WHERE account_number = ?";

                        double balance;
                        String accountType;

                        try (PreparedStatement check = connection.prepareStatement(checkSQL)) {
                            check.setString(1, accountNumber);

                            try (ResultSet result = check.executeQuery()) {
                                if (!result.next()) {
                                    message.setText("Account not found.");
                                    connection.rollback();
                                    return;
                                }

                                balance = result.getDouble("balance");
                                accountType = result.getString("account_type");
                            }
                        }

                        if ("Savings".equalsIgnoreCase(accountType)) {
                            message.setText("Savings accounts do not allow withdrawals.");
                            connection.rollback();
                            return;
                        }

                        if (amount > balance) {
                            message.setText("Insufficient funds.");
                            connection.rollback();
                            return;
                        }

                        String updateSQL =
                                "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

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
                            insert.setString(2, "WITHDRAWAL");
                            insert.setDouble(3, amount);
                            insert.setString(4, LocalDateTime.now().toString());
                            insert.executeUpdate();
                        }

                        connection.commit();

                        message.setText(
                                "Withdrawal successful! Remaining balance: BWP " +
                                        String.format("%.2f", balance - amount)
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
                message.setText("Withdrawal failed: " + e.getMessage());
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
                new Label("Withdrawal Amount"),
                amountField,
                withdrawButton,
                backButton,
                message
        );

        Scene scene = new Scene(layout, 450, 500);

        stage.setTitle("Banking System - Withdraw");
        stage.setScene(scene);
        stage.show();
    }
}

