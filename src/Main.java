import javafx.application.Application;
import javafx.stage.Stage;
import Views.TelaPrincipal;
import Views.TelaSplash;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        TelaSplash splash = new TelaSplash();
        splash.mostrarSplash(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

