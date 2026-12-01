
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LoginView {

    private Stage stage;

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        Label title = new Label("BANKING SYSTEM");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-text-fill: #163B68; -fx-font-weight: bold;");

        Label subtitle = new Label("Welcome! Please log in.");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setMaxWidth(250);

        Button loginButton = new Button("Login");
        Button clearButton = new Button("Clear");

        loginButton.setMaxWidth(250);
        clearButton.setMaxWidth(250);

        Label messageLabel = new Label();

        loginButton.setOnAction(event -> {

            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter both fields.");
                return;
            }

            if (username.equals("admin") &&
                    password.equals("1234")) {

                DashboardView dashboard = new DashboardView(stage);
                dashboard.show();

            } else {
                messageLabel.setText("Incorrect username or password.");
            }
        });

        clearButton.setOnAction(event -> {
            usernameField.clear();
            passwordField.clear();
            messageLabel.setText("");
        });

        VBox layout = new VBox(15);

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        layout.getChildren().addAll(
                title,
                subtitle,
                new Label("Username"),
                usernameField,
                new Label("Password"),
                passwordField,
                loginButton,
                clearButton,
                messageLabel
        );

        Scene scene = new Scene(layout, 450, 500);

        stage.setTitle("Banking System - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
