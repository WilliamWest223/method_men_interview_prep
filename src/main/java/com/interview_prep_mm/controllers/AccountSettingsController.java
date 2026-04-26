package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AccountSettingsController {

    @FXML
    private Label navUsernameLabel;

    @FXML
    private TextField searchProfileField;

    @FXML
    private Button adminNavButton;

    @FXML
    private Label avatarLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label accountTypeLabel;

    @FXML
    private Label memberSinceLabel;

    @FXML
    private Button becomeContributorButton;

    @FXML
    private Label feedbackLabel;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();

        if (currentUser == null) {
            return;
        }

        String username = currentUser.getUsername() != null ? currentUser.getUsername() : "User";
        if (navUsernameLabel != null) {
            navUsernameLabel.setText(username);
        }

        if (adminNavButton != null) {
            boolean isAdmin = currentUser != null && currentUser.isAdmin();
            adminNavButton.setVisible(isAdmin);
            adminNavButton.setManaged(isAdmin);
        }

        if (avatarLabel != null) {
            avatarLabel.setText(username.isEmpty() ? "?" : String.valueOf(username.charAt(0)).toUpperCase());
        }
        if (usernameLabel != null) {
            usernameLabel.setText(username);
        }
        if (memberSinceLabel != null) {
            String since = currentUser.getCreatedAt() != null ? currentUser.getCreatedAt().toString() : "N/A";
            memberSinceLabel.setText("Member since " + since);
        }
        if (accountTypeLabel != null) {
            if (currentUser.isAdmin()) {
                accountTypeLabel.setText("Admin");
                accountTypeLabel.getStyleClass().setAll("profile-badge-admin", "profile-sidebar-role");
            } else if (currentUser instanceof Contributor) {
                accountTypeLabel.setText("Contributor");
                accountTypeLabel.getStyleClass().setAll("profile-badge-contributor", "profile-sidebar-role");
            } else {
                accountTypeLabel.setText("Player");
                accountTypeLabel.getStyleClass().setAll("profile-badge-player", "profile-sidebar-role");
            }
        }
        if (becomeContributorButton != null) {
            boolean show = currentUser instanceof Player && !currentUser.isAdmin();
            becomeContributorButton.setVisible(show);
            becomeContributorButton.setManaged(show);
        }
    }

    @FXML
    private void handleDashboardNav() throws IOException {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.isAdmin()) {
            App.setRoot("admin-panel");
            return;
        }
        App.setRoot("dashboard");
    }

    @FXML
    private void handleQuestionsNav() throws IOException {
        App.setRoot("questions");
    }

    @FXML
    private void handleProfileNav() throws IOException {
        App.setRoot("account-settings");
    }

    @FXML
    private void handleAdminNav() throws IOException {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null || !currentUser.isAdmin()) {
            if (feedbackLabel != null) {
                feedbackLabel.setText("Admin panel is only available to admins.");
            }
            return;
        }
        App.setRoot("admin-panel");
    }

    @FXML
    private void handleSidebarOverview() throws IOException {
        App.setRoot("profile-settings");
    }

    @FXML
    private void handleSidebarAccount() {
        // Already on account settings.
    }

    @FXML
    private void handleSearchQuestions() throws IOException {
        String keyword = searchProfileField != null ? searchProfileField.getText().trim() : "";
        if (keyword.isEmpty()) {
            if (feedbackLabel != null) {
                feedbackLabel.setText("Enter a keyword to search questions.");
            }
            return;
        }
        Facade.getInstance().setPendingQuestionSearchKeyword(keyword);
        App.setRoot("questions");
    }

    @FXML
    private void handleBecomeContributor() throws IOException {
        App.setRoot("contributor-application");
    }

    @FXML
    private void handleDeleteAccount() throws IOException {
        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Delete Account");
        confirm.setHeaderText("Are you sure you want to delete your account?");
        confirm.setContentText("This action cannot be undone. All your data will be removed.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUser.deleteAccount();
            Facade.getInstance().saveAll();
        }
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    @FXML
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }
}
