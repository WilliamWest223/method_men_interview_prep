package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProfileSettingsController {

    @FXML private Label navUsernameLabel;
    @FXML private Button adminNavButton;
    @FXML private Label avatarLabel;
    @FXML private Label usernameLabel;
    @FXML private Label emailLabel;
    @FXML private Label accountTypeLabel;
    @FXML private Label memberSinceLabel;
    @FXML private Label currentStreakLabel;
    @FXML private Label longestStreakLabel;
    @FXML private Label questionsAttemptedLabel;
    @FXML private Label dailyProgressLabel;
    @FXML private TextField dailyGoalField;
    @FXML private Label goalDateLabel;
    @FXML private Label goalDateDetailLabel;
    @FXML private Label settingsFeedbackLabel;
    @FXML private Label accountStatusLabel;
    @FXML private Label bookmarksCountLabel;
    @FXML private Label solutionsCountLabel;
    @FXML private Label pageFeedbackLabel;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String username = currentUser.getUsername() != null ? currentUser.getUsername() : "User";

        if (navUsernameLabel != null) navUsernameLabel.setText(username);
        if (adminNavButton != null) {
            boolean isAdmin = currentUser.isAdmin();
            adminNavButton.setVisible(isAdmin);
            adminNavButton.setManaged(isAdmin);
        }

        // Avatar — first letter of username, uppercased
        if (avatarLabel != null) {
            avatarLabel.setText(username.isEmpty() ? "?" : String.valueOf(username.charAt(0)).toUpperCase());
        }

        if (usernameLabel != null) usernameLabel.setText(username);
        if (emailLabel != null) {
            String email = currentUser.getEmail();
            emailLabel.setText(email != null && !email.isBlank() ? email : "No email set");
        }

        // Account type badge
        if (accountTypeLabel != null) {
            if (currentUser.isAdmin()) {
                accountTypeLabel.setText("Admin");
                accountTypeLabel.getStyleClass().setAll("profile-badge-admin");
            } else if (currentUser instanceof Contributor) {
                accountTypeLabel.setText("Contributor");
                accountTypeLabel.getStyleClass().setAll("profile-badge-contributor");
            } else {
                accountTypeLabel.setText("Player");
                accountTypeLabel.getStyleClass().setAll("profile-badge-player");
            }
        }

        if (memberSinceLabel != null) {
            String since = currentUser.getCreatedAt() != null ? currentUser.getCreatedAt().toString() : "N/A";
            memberSinceLabel.setText("Member since " + since);
        }

        // Stats
        if (currentStreakLabel != null) currentStreakLabel.setText(String.valueOf(currentUser.getCurrentStreak()));
        if (longestStreakLabel != null) longestStreakLabel.setText(String.valueOf(currentUser.getLongestStreak()));
        if (questionsAttemptedLabel != null) {
            int count = currentUser.getAttemptedQuestions() != null ? currentUser.getAttemptedQuestions().size() : 0;
            questionsAttemptedLabel.setText(String.valueOf(count));
        }
        if (dailyProgressLabel != null) {
            dailyProgressLabel.setText(currentUser.getCurrentProgress() + "/" + currentUser.getQuestionsPerDay());
        }

        // Daily goal field
        if (dailyGoalField != null) dailyGoalField.setText(String.valueOf(currentUser.getQuestionsPerDay()));

        String goalDateStr = currentUser.getGoalDate() != null ? currentUser.getGoalDate().toString() : "Not set";
        if (goalDateLabel != null) goalDateLabel.setText(goalDateStr);
        if (goalDateDetailLabel != null) goalDateDetailLabel.setText(goalDateStr.equals("Not set") ? "—" : goalDateStr);

        // Account details
        if (accountStatusLabel != null) {
            String status = currentUser.getAccountStatus() != null ? currentUser.getAccountStatus().toString() : "ACTIVE";
            accountStatusLabel.setText(status);
        }
        if (bookmarksCountLabel != null) {
            int bmCount = currentUser.getBookmarkedQuestions() != null ? currentUser.getBookmarkedQuestions().size() : 0;
            bookmarksCountLabel.setText(String.valueOf(bmCount));
        }
        if (solutionsCountLabel != null) {
            int solCount = currentUser.getSolutions() != null ? currentUser.getSolutions().size() : 0;
            solutionsCountLabel.setText(String.valueOf(solCount));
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
    private void handleProfileNav() {
        // Already on profile — no-op
    }

    @FXML
    private void handleAdminNav() throws IOException {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null || !currentUser.isAdmin()) {
            setFeedback("Admin panel is only available to admins.");
            return;
        }
        App.setRoot("admin-panel");
    }

    @FXML
    private void handleSaveGoal() {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String text = dailyGoalField != null ? dailyGoalField.getText().trim() : "";
        try {
            int goal = Integer.parseInt(text);
            if (goal < 1 || goal > 50) {
                setFeedback("Goal must be between 1 and 50 questions.");
                return;
            }
            currentUser.setQuestionsPerDay(goal);
            Facade.getInstance().saveAll();
            setFeedback("Daily goal updated to " + goal + " questions per day.");
            if (dailyProgressLabel != null) {
                dailyProgressLabel.setText(currentUser.getCurrentProgress() + "/" + goal);
            }
        } catch (NumberFormatException e) {
            setFeedback("Please enter a valid whole number.");
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    private void setFeedback(String msg) {
        if (settingsFeedbackLabel != null) settingsFeedbackLabel.setText(msg);
    }
}
