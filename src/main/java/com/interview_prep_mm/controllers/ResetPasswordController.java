package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class ResetPasswordController {

    @FXML
    private TextField emailField;

    @FXML
    private void initialize() {
        // Screen setup if needed later
    }

    @FXML
    private void handleSendResetLink() {
        String email = emailField.getText();

        if (email == null || email.trim().isEmpty()) {
            System.out.println("Please enter an email address.");
            return;
        }

        System.out.println("Reset link requested for: " + email);
    }

    @FXML
    private void handleSignIn() throws IOException {
        App.setRoot("home");
    }
}