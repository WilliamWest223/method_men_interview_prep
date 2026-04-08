package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML
    private Label navUsernameLabel;

    @FXML
    private Label greetingLabel;

    @FXML
    public void initialize() {
        User currentUser = Facade.getInstance().getCurrentUser();
        String username = "User";

        if (currentUser != null && currentUser.getUsername() != null && !currentUser.getUsername().isBlank()) {
            username = currentUser.getUsername();
        }

        if (navUsernameLabel != null) {
            navUsernameLabel.setText(username);
        }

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
        Facade.getInstance().logout();
        App.setRoot("home");
    }
}