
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

public class BalanceView {

    private Stage stage;

    public BalanceView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("CHECK ACCOUNT BALANCE");
        title.setFont(Font.font("Arial", 22));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        TextField accountField = new TextField();
        accountField.setPromptText("Enter account number");

        Label balanceLabel = new Label("Your balance will appear here.");
        balanceLabel.setStyle("-fx-font-size: 17px;");

        Button checkButton = new Button("Check Balance");
        Button backButton = new Button("Back to Dashboard");

        checkButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMaxWidth(Double.MAX_VALUE);

        checkButton.setOnAction(event -> {

            String accountNumber = accountField.getText().trim();

            if (accountNumber.isEmpty()) {
                balanceLabel.setText("Please enter an account number.");
                return;
            }

            String sql =
                    "SELECT balance, account_type FROM accounts WHERE account_number = ?";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, accountNumber);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        double balance = result.getDouble("balance");
                        String accountType = result.getString("account_type");

                        balanceLabel.setText(
                                "Account Type: " + accountType +
                                        "\nAvailable Balance: BWP " +
                                        String.format("%.2f", balance)
                        );

                    } else {
                        balanceLabel.setText("Account not found.");
                    }
                }

            } catch (Exception e) {
                balanceLabel.setText("Error: " + e.getMessage());
            }
        });

        backButton.setOnAction(event -> {
            new DashboardView(stage).show();
        });

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        layout.getChildren().addAll(
                title,
                new Label("Account Number"),
                accountField,
                checkButton,
                balanceLabel,
                backButton
        );

        Scene scene = new Scene(layout, 450, 500);

        stage.setTitle("Banking System - Check Balance");
        stage.setScene(scene);
        stage.show();
    }
}
