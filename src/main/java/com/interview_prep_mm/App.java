package com.interview_prep_mm;

import java.io.IOException;

import com.interview_prep_mm.model.Facade;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static String currentUsername = "";

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("home"), 1280, 720);
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());
        stage.setTitle("Method Men");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        Facade.getInstance().shutdown();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }
    
    public static void setCurrentUsername(String username) {
        currentUsername = username;
    }

}