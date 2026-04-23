package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class ContributorApplicationController {
    @FXML
    private TextArea statementArea;

    @FXML
    private TextField filePathField;

    @FXML
    private Label feedbackLabel;

    @FXML
    public void initialize() throws IOException {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();
        if (!(currentUser instanceof Player player)) {
            App.setRoot("profile-settings");
            return;
        }

        if (player.getContributorApplicationStatement() != null) {
            statementArea.setText(player.getContributorApplicationStatement());
        }
        if (player.getContributorApplicationFilePath() != null) {
            filePathField.setText(player.getContributorApplicationFilePath());
        }
    }

    @FXML
    private void handleSubmitApplication() {
        String statement = statementArea.getText() == null ? "" : statementArea.getText().trim();
        String filePath = filePathField.getText() == null ? "" : filePathField.getText().trim();

        if (statement.isEmpty()) {
            feedbackLabel.setText("Please add a short statement.");
            return;
        }
        if (filePath.isEmpty()) {
            feedbackLabel.setText("Please select a resume/certification file.");
            return;
        }

        boolean submitted = Facade.getInstance().submitContributorApplication(statement, filePath);
        feedbackLabel.setText(submitted
                ? "Application submitted. Admins can now review your statement and file."
                : "Unable to submit application. Check your file path and try again.");
    }

    @FXML
    private void handleBrowseFile() {
        Window owner = filePathField != null && filePathField.getScene() != null
                ? filePathField.getScene().getWindow()
                : null;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Resume or Certification");
        java.io.File selected = fileChooser.showOpenDialog(owner);
        if (selected != null) {
            filePathField.setText(selected.getAbsolutePath());
        }
    }

    @FXML
    private void handleBackToProfile() throws IOException {
        App.setRoot("profile-settings");
    }
}