package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class AdminSettingsController {

    @FXML
    private Label feedbackLabel;

    @FXML
    private void initialize() {
        Facade.getInstance().initialize();
        setFeedback("This feature is coming soon.");
    }

    @FXML
    private void handleBack() throws IOException {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.isAdmin()) {
            App.setRoot("admin-panel");
        } else {
            App.setRoot("dashboard");
        }
    }

    private void setFeedback(String message) {
        if (feedbackLabel != null) {
            feedbackLabel.setText(message);
        }
    }
}
