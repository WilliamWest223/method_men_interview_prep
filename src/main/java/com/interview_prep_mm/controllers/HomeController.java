package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class HomeController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private ImageView logoImageView;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();

        if (logoImageView != null) {
            var logoUrl = App.class.getResource("/images/MethodMenLogo.png");
            if (logoUrl != null) {
                logoImageView.setImage(new Image(logoUrl.toExternalForm()));
            }
        }

        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }

    @FXML
    private void handleSignIn() throws IOException {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        User user = Facade.getInstance().login(username, password);

        if (user != null) {
            errorLabel.setText("");
            if (user.isAdmin()) {
                App.setRoot("admin-panel");
            } else {
                App.setRoot("dashboard");
            }
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    private void goToDashboard() throws IOException {
        handleSignIn();
    }

    @FXML
    private void goToSignup() throws IOException {
        App.setRoot("signup");
    }
    
    @FXML
    private void goToResetPassword() throws IOException {
    App.setRoot("resetpassword");
    }
}