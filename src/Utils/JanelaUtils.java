package Utils;

import javafx.scene.image.Image;
import javafx.stage.Stage;

public class JanelaUtils {
    private static final Image ICON = new Image(JanelaUtils.class.getResourceAsStream("/assets/icone.png"));

    public static void aplicarIcone(Stage stage) {
        stage.getIcons().add(ICON);
    }
}
