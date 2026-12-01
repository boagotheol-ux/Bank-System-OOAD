
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        stage.setTitle("Banking System");

        LoginView loginView = new LoginView(stage);

        loginView.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
