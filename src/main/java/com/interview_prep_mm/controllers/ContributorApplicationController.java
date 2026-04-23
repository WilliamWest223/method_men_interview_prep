package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class ContributorApplicationController {

    @FXML
    private void handleSubmitApplication() throws IOException {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Application Submitted");
        alert.setHeaderText("Your application has been submitted for review.");
        alert.setContentText("An admin will review your request and promote your account if approved.");
        alert.showAndWait();
        App.setRoot("dashboard");
    }

    @FXML
    private void handleBackToProfile() throws IOException {
        App.setRoot("profile-settings");
    }
}