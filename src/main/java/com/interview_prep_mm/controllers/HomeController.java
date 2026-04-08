package com.interview_prep_mm.controllers;
 
import java.io.IOException;
 
import com.interview_prep_mm.App;
 
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
 
public class HomeController {
 
    @FXML
    private TextField usernameField;
 
    @FXML
    private void goToDashboard() throws IOException {
        // Store the username so DashboardController can display it
        String username = usernameField.getText().trim();
        App.setCurrentUsername(username.isEmpty() ? "User" : username);
        App.setRoot("dashboard");
    }
 
    @FXML
    private void goToSignup() throws IOException {
        App.setRoot("login");
    }
}