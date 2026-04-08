package com.interview_prep_mm.controllers;
 
import java.io.IOException;
 
import com.interview_prep_mm.App;
 
import javafx.fxml.FXML;
import javafx.scene.control.Label;
 
public class DashboardController {
 
    @FXML
    private Label navUsernameLabel;
 
    @FXML
    private Label greetingLabel;
 
    @FXML
    public void initialize() {
        String username = App.getCurrentUsername();
 
        // Show username chip in the navbar
        if (navUsernameLabel != null) {
            navUsernameLabel.setText(username);
        }
 
        // Personalise the greeting
        if (greetingLabel != null) {
            greetingLabel.setText("Welcome " + username + "!");
        }
    }
 
    @FXML
    private void goToHome() throws IOException {
        App.setRoot("home");
    }
 
    @FXML
    private void handleLogout() throws IOException {
        App.setCurrentUsername("");
        App.setRoot("home");
    }
}