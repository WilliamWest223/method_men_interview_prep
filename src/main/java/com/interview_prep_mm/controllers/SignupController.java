package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.time.LocalDate;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class SignupController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private DatePicker dobPicker;
    @FXML private Label errorLabel;
    @FXML private ImageView logoImageView;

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
    private void handleSignUp() throws IOException {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        LocalDate dob = dobPicker.getValue();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || dob == null) {
            errorLabel.setText("All fields are required.");
            return;
        }

        if (password.length() < 8) {
            errorLabel.setText("Password must be at least 8 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        if (!email.contains("@")) {
            errorLabel.setText("Please enter a valid email address.");
            return;
        }

        if (dob.isAfter(LocalDate.now().minusYears(13))) {
            errorLabel.setText("You must be at least 13 years old to register.");
            return;
        }

        User newUser = Facade.getInstance().register(username, password, email, dob);

        if (newUser == null) {
            errorLabel.setText("Username or email is already taken.");
            return;
        }

        App.setRoot("home");
    }

    @FXML
    private void goToLogin() throws IOException {
        App.setRoot("home");
    }
}
