package Views;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class TelaSplash {

    public void mostrarSplash(Stage stagePrimario) {

        Stage splashStage = new Stage(StageStyle.UNDECORATED);

        ImageView splashImg = new ImageView(new Image(getClass().getResourceAsStream("/assets/splash.png")));

        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(800);

        StackPane barraContainer = new StackPane(progressBar);
        barraContainer.setAlignment(Pos.BOTTOM_CENTER);
        barraContainer.setPrefSize(800, 600);

        StackPane layout = new StackPane(splashImg, barraContainer);

        Scene cena = new Scene(layout, 800, 600);
        splashStage.setScene(cena);
        splashStage.centerOnScreen();
        splashStage.show();

        Timeline timeline = new Timeline();
        final double[] progresso = {0.0};
        KeyFrame frame = new KeyFrame(Duration.millis(50), event -> {
            progresso[0] += 0.02; // velocidade de avanço
            progressBar.setProgress(progresso[0]);
            if (progresso[0] >= 1.0) {
                timeline.stop();
                splashStage.close();

                // Iniciar tela principal
                TelaPrincipal telaPrincipal = new TelaPrincipal();
                telaPrincipal.start(stagePrimario);
            }
        });
        timeline.getKeyFrames().add(frame);
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }
}