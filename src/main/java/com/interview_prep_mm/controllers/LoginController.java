package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class LoginController {

    @FXML
    private TextField txt_username;
    
    @FXML
    private void switchToHome() throws IOException {
        App.setRoot("home");
    }

    @FXML
    void login(ActionEvent event) {
        String userName = txt_username.getText();
        String 
    }
}