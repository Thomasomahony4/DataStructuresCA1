package datastructures2ca1.datastruturesca1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Driver extends Application {

    static Scene mainScene;
    static Stage mainStage;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Driver.class.getResource("BloodCellAnalyser.fxml"));
        mainScene = new Scene(fxmlLoader.load(), 626, 500);
        stage.setTitle("MainMenu");
        stage.setScene(mainScene);
        stage.show();
        this.mainStage = stage;
    }

    public static void main(String[]args){
        launch();
    }
}