
import Database.DBConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class AccountView {

    private Stage stage;

    public AccountView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("ACCOUNT MANAGEMENT");
        title.setFont(Font.font("Arial", 23));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        TextField accountNumberField = new TextField();
        accountNumberField.setPromptText("Enter account number e.g. ACC011");

        TextField customerIdField = new TextField();
        customerIdField.setPromptText("Enter customer ID");

        ComboBox<String> accountType = new ComboBox<>();
        accountType.getItems().addAll("Savings", "Investment", "Cheque");
        accountType.setPromptText("Select account type");
        accountType.setMaxWidth(Double.MAX_VALUE);

        TextField balanceField = new TextField();
        balanceField.setPromptText("Enter opening balance");

        TextField branchField = new TextField();
        branchField.setPromptText("Enter branch");

        CheckBox employedCheckBox = new CheckBox("Customer is employed");

        TextField employerField = new TextField();
        employerField.setPromptText("Enter employer name");

        TextField companyAddressField = new TextField();
        companyAddressField.setPromptText("Enter company address");

        Label messageLabel = new Label();

        Button openButton = new Button("Open Account");
        Button refreshButton = new Button("Refresh Accounts");
        Button backButton = new Button("Back to Dashboard");

        // Account table
        TableView<ObservableList<String>> table = new TableView<>();

        String[] columnNames = {
                "Account Number", "Customer ID", "Account Type",
                "Balance (BWP)", "Branch"
        };

        for (int i = 0; i < columnNames.length; i++) {

            final int index = i;

            TableColumn<ObservableList<String>, String> column =
                    new TableColumn<>(columnNames[i]);

            column.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(
                            data.getValue().get(index)
                    )
            );

            column.setPrefWidth(135);
            table.getColumns().add(column);
        }

        // Load accounts
        Runnable loadAccounts = () -> {

            ObservableList<ObservableList<String>> records =
                    FXCollections.observableArrayList();

            String sql = """
                SELECT account_number, customer_id, account_type,
                       balance, branch
                FROM accounts
                ORDER BY account_number
                """;

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    ObservableList<String> row =
                            FXCollections.observableArrayList();

                    row.add(result.getString("account_number"));
                    row.add(String.valueOf(result.getInt("customer_id")));
                    row.add(result.getString("account_type"));
                    row.add(String.format("%.2f", result.getDouble("balance")));
                    row.add(result.getString("branch"));

                    records.add(row);
                }

                table.setItems(records);

                messageLabel.setText(
                        "Total accounts: " + records.size()
                );

            } catch (Exception e) {

                messageLabel.setText(
                        "Error loading accounts: " + e.getMessage()
                );
            }
        };

        // Open new account
        openButton.setOnAction(event -> {

            String accountNumber = accountNumberField.getText().trim();
            String customerIdText = customerIdField.getText().trim();
            String type = accountType.getValue();
            String balanceText = balanceField.getText().trim();
            String branch = branchField.getText().trim();

            if (accountNumber.isEmpty() || customerIdText.isEmpty()
                    || type == null || balanceText.isEmpty()
                    || branch.isEmpty()) {

                messageLabel.setText("Please complete all required fields.");
                return;
            }

            int customerId;
            double balance;

            try {
                customerId = Integer.parseInt(customerIdText);
                balance = Double.parseDouble(balanceText);

                if (customerId <= 0 || balance < 0) {
                    messageLabel.setText("Enter a valid customer ID and balance.");
                    return;
                }

            } catch (NumberFormatException e) {
                messageLabel.setText("Customer ID and balance must be numbers.");
                return;
            }

            if (type.equals("Investment") && balance < 500) {
                messageLabel.setText(
                        "Investment accounts require at least BWP 500."
                );
                return;
            }

            String employer = null;
            String companyAddress = null;

            if (type.equals("Cheque")) {

                if (!employedCheckBox.isSelected()
                        || employerField.getText().trim().isEmpty()
                        || companyAddressField.getText().trim().isEmpty()) {

                    messageLabel.setText(
                            "Cheque accounts require employment and company details."
                    );
                    return;
                }

                employer = employerField.getText().trim();
                companyAddress = companyAddressField.getText().trim();
            }

            String sql = """
                INSERT INTO accounts
                (account_number, customer_id, account_type, balance,
                 branch, employment_company, company_address)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, accountNumber);
                statement.setInt(2, customerId);
                statement.setString(3, type);
                statement.setDouble(4, balance);
                statement.setString(5, branch);
                statement.setString(6, employer);
                statement.setString(7, companyAddress);

                statement.executeUpdate();

                messageLabel.setText("Account opened successfully!");

                accountNumberField.clear();
                customerIdField.clear();
                accountType.setValue(null);
                balanceField.clear();
                branchField.clear();
                employedCheckBox.setSelected(false);
                employerField.clear();
                companyAddressField.clear();

                loadAccounts.run();

            } catch (Exception e) {

                messageLabel.setText(
                        "Account opening failed: " + e.getMessage()
                );
            }
        });

        refreshButton.setOnAction(event -> loadAccounts.run());

        backButton.setOnAction(event ->
                new DashboardView(stage).show()
        );

        VBox layout = new VBox(
                12,
                title,
                new Label("Account Number"), accountNumberField,
                new Label("Customer ID"), customerIdField,
                new Label("Account Type"), accountType,
                new Label("Opening Balance"), balanceField,
                new Label("Branch"), branchField,
                employedCheckBox,
                employerField,
                companyAddressField,
                openButton,
                new Label("REGISTERED ACCOUNTS"),
                table,
                refreshButton,
                backButton,
                messageLabel
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 850, 800);

        stage.setTitle("Banking System - Account Management");
        stage.setScene(scene);
        stage.show();

        loadAccounts.run();
    }
}
