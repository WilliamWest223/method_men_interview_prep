package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;

import javafx.fxml.FXML;

public class ContributorApplicationController {

    @FXML
    private void handleBackToProfile() throws IOException {
        App.setRoot("profile-settings");
    }
}
