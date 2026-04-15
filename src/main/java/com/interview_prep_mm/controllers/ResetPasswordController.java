package com.interview_prep_mm.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

public class ResetPasswordController {

    @FXML
    private TextField emailField;

    @FXML
    private ImageView logoImageView;

    @FXML
    private void initialize() {
        // Load logo here if needed
        // Example:
        // logoImageView.setImage(new Image(getClass().getResource("/images/methodmenlogo.png").toExternalForm()));
    }

    @FXML
    private void handleSendResetLink() {
        System.out.println("Send reset link clicked for: " + emailField.getText());
    }

    @FXML
    private void handleSignIn() {
        System.out.println("Navigate back to sign in screen");
    }
}