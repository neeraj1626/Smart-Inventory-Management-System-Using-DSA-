import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.DashboardView;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new DashboardView(), 900, 600);
        stage.setTitle("Smart Inventory Management");
        stage.setScene(scene);
        stage.show();
        scene.getStylesheets().add(
                getClass().getResource("/styles/dark-theme.css").toExternalForm()
        );

    }

    public static void main(String[] args) {
        launch();
    }

}
