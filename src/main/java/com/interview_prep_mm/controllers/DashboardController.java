package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;

import javafx.fxml.FXML;

public class DashboardController {

    @FXML
    private void goToHome() throws IOException {
        App.setRoot("home");
    }
}