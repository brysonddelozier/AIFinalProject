package SnakeRoyale;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

public class SnakeRoyale extends Application {
    @Override

    public void start(Stage primaryStage) throws Exception{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("SnakeRoyale.fxml"));

        Parent root = loader.load();

        primaryStage.setTitle("Snake Royale");
        primaryStage.setScene(new Scene(root, GameConfig.MAX_X, GameConfig.MAX_Y));
        primaryStage.show();
        root.requestFocus();

    }

    public static void main(String[] args) {
        launch(args);
    }
}
