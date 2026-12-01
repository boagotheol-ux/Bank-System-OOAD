

import Database.DBConnection;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardView {

    private Stage stage;

    public DashboardView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        // Dashboard title
        Label title = new Label("BANKING SYSTEM");
        title.setFont(Font.font("Arial", 28));
        title.setStyle(
                "-fx-text-fill: white; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Welcome to your Banking Dashboard"
        );
        subtitle.setStyle(
                "-fx-text-fill: #DCE6F2; -fx-font-size: 14px;"
        );

        VBox header = new VBox(10, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(30));
        header.setStyle("-fx-background-color: #163B68;");

        // Account overview
        Label overviewTitle = new Label("ACCOUNT OVERVIEW");
        overviewTitle.setFont(Font.font("Arial", 18));
        overviewTitle.setStyle(
                "-fx-text-fill: #163B68; -fx-font-weight: bold;"
        );

        Label balance = new Label("Total Balance");

        Label amount = new Label("Loading...");
        amount.setFont(Font.font("Arial", 28));
        amount.setStyle(
                "-fx-text-fill: #163B68; -fx-font-weight: bold;"
        );

        // Get total balance from database
        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT SUM(balance) AS total_balance FROM accounts"
                );
                ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                double total = result.getDouble("total_balance");

                amount.setText(
                        String.format("BWP %.2f", total)
                );
            }

        } catch (Exception e) {

            amount.setText("Unable to load balance");
            e.printStackTrace();
        }

        VBox overview = new VBox(
                12,
                overviewTitle,
                balance,
                amount
        );

        overview.setAlignment(Pos.CENTER);
        overview.setPadding(new Insets(25));
        overview.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #DCE3EC;" +
                        "-fx-border-radius: 12;"
        );

        // Dashboard buttons
        Button customerButton = new Button("Register Customer");
        Button accountButton = new Button("Open Account");
        Button depositButton = new Button("Deposit Money");
        Button withdrawButton = new Button("Withdraw Money");
        Button balanceButton = new Button("Check Balance");
        Button transactionButton = new Button("View Transactions");
        Button logoutButton = new Button("Logout");

        Button[] buttons = {
                customerButton,
                accountButton,
                depositButton,
                withdrawButton,
                balanceButton,
                transactionButton,
                logoutButton
        };

        for (Button button : buttons) {

            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(42);

            button.setStyle(
                    "-fx-background-color: #163B68;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14px;" +
                            "-fx-background-radius: 7;"
            );
        }

        // Button navigation
        customerButton.setOnAction(event ->
                new CustomerView(stage).show()
        );

        accountButton.setOnAction(event ->
                new AccountView(stage).show()
        );

        depositButton.setOnAction(event ->
                new DepositView(stage).show()
        );

        withdrawButton.setOnAction(event ->
                new WithdrawView(stage).show()
        );

        balanceButton.setOnAction(event ->
                new BalanceView(stage).show()
        );

        transactionButton.setOnAction(event ->
                new TransactionView(stage).show()
        );

        logoutButton.setOnAction(event ->
                new LoginView(stage).show()
        );

        // Menu layout
        VBox menu = new VBox(
                12,
                customerButton,
                accountButton,
                depositButton,
                withdrawButton,
                balanceButton,
                transactionButton,
                logoutButton
        );

        menu.setPadding(new Insets(25));
        menu.setAlignment(Pos.CENTER);
        menu.setMaxWidth(400);

        // Main dashboard layout
        VBox mainLayout = new VBox(
                25,
                header,
                overview,
                menu
        );

        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle(
                "-fx-background-color: #F4F7FB;"
        );

        ScrollPane scrollPane = new ScrollPane(mainLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F4F7FB;"
        );

        Scene scene = new Scene(scrollPane, 650, 750);

        stage.setTitle("Banking System - Dashboard");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }
}
