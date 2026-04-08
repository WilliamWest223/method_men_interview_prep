package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;

import javafx.fxml.FXML;

public class HomeController {

    @FXML
    private void goToDashboard() throws IOException {
        App.setRoot("dashboard");
    }
    
    @FXML
    private void goToSignup() throws IOException {
        App.setRoot("login");
    }
}
