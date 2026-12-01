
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

public class TransactionView {

    private Stage stage;

    public TransactionView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("TRANSACTION HISTORY");
        title.setFont(Font.font("Arial", 23));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        Label subtitle = new Label("Opening transactions and account activity");

        TableView<ObservableList<String>> table = new TableView<>();

        String[] columns = {
                "Transaction ID", "Account Number",
                "Transaction Type", "Amount (BWP)", "Date"
        };

        for (int i = 0; i < columns.length; i++) {

            final int index = i;

            TableColumn<ObservableList<String>, String> column =
                    new TableColumn<>(columns[i]);

            column.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(
                            data.getValue().get(index)
                    )
            );

            column.setPrefWidth(125);
            table.getColumns().add(column);
        }

        ObservableList<ObservableList<String>> records =
                FXCollections.observableArrayList();

        String sql = """
            SELECT transaction_id, account_number,
                   transaction_type, amount, transaction_date
            FROM transactions
            ORDER BY transaction_id
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                ObservableList<String> row =
                        FXCollections.observableArrayList();

                row.add(String.valueOf(result.getInt("transaction_id")));
                row.add(result.getString("account_number"));
                row.add(result.getString("transaction_type"));
                row.add(String.format("%.2f", result.getDouble("amount")));
                row.add(result.getString("transaction_date"));

                records.add(row);
            }

            table.setItems(records);

        } catch (Exception e) {

            new Alert(
                    Alert.AlertType.ERROR,
                    "Could not load transactions: " + e.getMessage()
            ).showAndWait();
        }

        Label countLabel = new Label(
                "Total transactions: " + records.size()
        );

        Button refreshButton = new Button("Refresh");
        Button backButton = new Button("Back to Dashboard");

        refreshButton.setOnAction(event -> show());

        backButton.setOnAction(event ->
                new DashboardView(stage).show()
        );

        VBox layout = new VBox(
                15, title, subtitle, table, countLabel,
                refreshButton, backButton
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        Scene scene = new Scene(layout, 750, 600);

        stage.setTitle("Banking System - Transactions");
        stage.setScene(scene);
        stage.show();
    }
}
