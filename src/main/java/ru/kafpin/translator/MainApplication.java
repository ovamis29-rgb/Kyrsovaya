package ru.kafpin.translator;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;



import java.io.IOException;

public class MainApplication extends Application {
    private static Stage stage;
    @Override
    public void start(Stage primaryStage) throws Exception {
        MainApplication.stage = primaryStage;
        try{
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load(),1400,750);
            primaryStage.setTitle("Транслятор");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Platform.exit();
        }
    }
    public static void main(String[] args) {
        launch();
    }

    public static Stage getStage() {
        return stage;
    }
}
