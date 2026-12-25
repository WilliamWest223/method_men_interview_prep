package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ResetPasswordController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private Label feedbackLabel;

    @FXML
    private ImageView logoImageView;

    @FXML
    private void initialize() {
        Facade.getInstance().initialize();
        if (logoImageView != null) {
            var logoUrl = App.class.getResource("/images/MethodMenLogo.png");
            if (logoUrl != null) {
                logoImageView.setImage(new Image(logoUrl.toExternalForm()));
            }
        }
        if (feedbackLabel != null) {
            feedbackLabel.setText("");
        }
    }

    @FXML
    private void handleSendResetLink() {
        String username = usernameField != null ? usernameField.getText() : null;
        String currentPassword = currentPasswordField != null ? currentPasswordField.getText() : null;
        String newPassword = newPasswordField != null ? newPasswordField.getText() : null;

        if (username == null || username.trim().isEmpty()) {
            setFeedback("Please enter a username.");
            return;
        }
        boolean adminActor = Facade.getInstance().getCurrentUser() != null
                && Facade.getInstance().getCurrentUser().isAdmin();
        if (!adminActor && (currentPassword == null || currentPassword.isEmpty())) {
            setFeedback("Please enter your current password.");
            return;
        }
        if (newPassword == null || newPassword.isEmpty()) {
            setFeedback("Please enter a new password.");
            return;
        }

        // Same message for unknown user and wrong password: do not reveal which usernames exist.
        if (!Facade.getInstance().resetPassword(username.trim(), currentPassword, newPassword)) {
            setFeedback("Could not reset password. Check the username and current password.");
            return;
        }
        setFeedback("Password reset successful. You may now sign in.");
    }

    @FXML
    private void handleSignIn() throws IOException {
        App.setRoot("home");
    }

    private void setFeedback(String message) {
        if (feedbackLabel != null) {
            feedbackLabel.setText(message);
        } else {
            System.out.println(message);
        }
    }
}
