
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

public class CustomerView {

    private Stage stage;

    public CustomerView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("CUSTOMER MANAGEMENT");
        title.setFont(Font.font("Arial", 23));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        // Customer registration fields
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Enter first name");

        TextField surnameField = new TextField();
        surnameField.setPromptText("Enter surname");

        TextField addressField = new TextField();
        addressField.setPromptText("Enter address");

        ComboBox<String> customerType = new ComboBox<>();
        customerType.getItems().addAll("Individual", "Company");
        customerType.setPromptText("Select customer type");
        customerType.setMaxWidth(Double.MAX_VALUE);

        Button registerButton = new Button("Register Customer");
        Button refreshButton = new Button("Refresh Customers");
        Button backButton = new Button("Back to Dashboard");

        Label messageLabel = new Label();

        // Customer table
        TableView<ObservableList<String>> table = new TableView<>();

        String[] columnNames = {
                "Customer ID", "First Name", "Surname", "Address", "Customer Type"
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

            column.setPrefWidth(125);
            table.getColumns().add(column);
        }

        // Load customers from database
        Runnable loadCustomers = () -> {

            ObservableList<ObservableList<String>> records =
                    FXCollections.observableArrayList();

            String sql = "SELECT * FROM customers ORDER BY customer_id";

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    ObservableList<String> row =
                            FXCollections.observableArrayList();

                    row.add(String.valueOf(result.getInt("customer_id")));
                    row.add(result.getString("first_name"));
                    row.add(result.getString("surname"));
                    row.add(result.getString("address"));
                    row.add(result.getString("customer_type"));

                    records.add(row);
                }

                table.setItems(records);

                messageLabel.setText(
                        "Total customers: " + records.size()
                );

            } catch (Exception e) {
                messageLabel.setText(
                        "Error loading customers: " + e.getMessage()
                );
            }
        };

        // Register customer
        registerButton.setOnAction(event -> {

            String firstName = firstNameField.getText().trim();
            String surname = surnameField.getText().trim();
            String address = addressField.getText().trim();
            String type = customerType.getValue();

            if (firstName.isEmpty() || surname.isEmpty()
                    || address.isEmpty() || type == null) {

                messageLabel.setText("Please complete all fields.");
                return;
            }

            String sql = """
                INSERT INTO customers
                (first_name, surname, address, customer_type)
                VALUES (?, ?, ?, ?)
                """;

            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, firstName);
                statement.setString(2, surname);
                statement.setString(3, address);
                statement.setString(4, type);

                statement.executeUpdate();

                messageLabel.setText("Customer registered successfully!");

                firstNameField.clear();
                surnameField.clear();
                addressField.clear();
                customerType.setValue(null);

                loadCustomers.run();

            } catch (Exception e) {

                messageLabel.setText(
                        "Registration failed: " + e.getMessage()
                );
            }
        });

        refreshButton.setOnAction(event -> loadCustomers.run());

        backButton.setOnAction(event ->
                new DashboardView(stage).show()
        );

        VBox layout = new VBox(
                12,
                title,
                new Label("First Name"),
                firstNameField,
                new Label("Surname"),
                surnameField,
                new Label("Address"),
                addressField,
                new Label("Customer Type"),
                customerType,
                registerButton,
                new Label("REGISTERED CUSTOMERS"),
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

        Scene scene = new Scene(scrollPane, 800, 750);

        stage.setTitle("Banking System - Customer Management");
        stage.setScene(scene);
        stage.show();

        loadCustomers.run();
    }
}
