package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ContributorSettingsController {

    @FXML 
    private Label navUsernameLabel;

    @FXML
     private Button adminNavButton;

    @FXML 
    private Label avatarLabel;

    @FXML 
    private Label usernameLabel;

    @FXML
     private Label emailLabel;

    @FXML 
    private Label accountTypeLabel;

    @FXML 
    private Label memberSinceLabel;

    @FXML 
    private Label degreeDisplayLabel;

    @FXML 
    private Label currentStreakLabel;

    @FXML 
    private Label longestStreakLabel;

    @FXML 
    private Label questionsCreatedLabel;

    @FXML 
    private Label questionsAttemptedLabel;

    @FXML 
    private TextField dailyGoalField;

    @FXML 
    private TextField degreeField;

    @FXML 
    private Label contributorStatusLabel;

    @FXML 
    private Label accountStatusLabel;

    @FXML 
    private Label resumeLabel;

    @FXML 
    private Label settingsFeedbackLabel;

    @FXML 
    private VBox createdQuestionsContainer;

    @FXML 
    private Label pageFeedbackLabel;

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

        if (avatarLabel != null) {
            avatarLabel.setText(username.isEmpty() ? "?" : String.valueOf(username.charAt(0)).toUpperCase());
        }

        if (usernameLabel != null) usernameLabel.setText(username);
        if (emailLabel != null) {
            String email = currentUser.getEmail();
            emailLabel.setText(email != null && !email.isBlank() ? email : "No Email chosen");
        }

        if (accountTypeLabel != null) {
            if (currentUser.isAdmin()) {
                accountTypeLabel.setText("Admin");
                accountTypeLabel.getStyleClass().setAll("profile-badge-admin");
            } else {
                accountTypeLabel.setText("Contributor");
                accountTypeLabel.getStyleClass().setAll("profile-badge-contributor");
            }
        }

        if (memberSinceLabel != null) {
            String since = currentUser.getCreatedAt() != null ? currentUser.getCreatedAt().toString() : "N/A";
            memberSinceLabel.setText("Member since " + since);
        }

        if (currentUser instanceof Contributor) {
            Contributor contributor = (Contributor) currentUser;

            String degree = contributor.getDegree() != null ? contributor.getDegree() : "";
            if (degreeDisplayLabel != null) {
                degreeDisplayLabel.setText(degree.isBlank() ? "No degree chosen" : degree);
            }
            if (degreeField != null) {
                degreeField.setText(degree);
            }

            if (contributorStatusLabel != null) {
                String status = contributor.getContributorStatus() != null ? contributor.getContributorStatus() : "UNKNOWN";
                contributorStatusLabel.setText(status);
            }

            if (questionsCreatedLabel != null) {
                int count = contributor.getCreatedQuestions() != null ? contributor.getCreatedQuestions().size() : 0;
                questionsCreatedLabel.setText(String.valueOf(count));
            }

            if (resumeLabel != null) {
                resumeLabel.setText(contributor.getResume() != null ? contributor.getResume().getName() : "No resume uploaded");
            }
        }

        if (currentStreakLabel != null) currentStreakLabel.setText(String.valueOf(currentUser.getCurrentStreak()));
        if (longestStreakLabel != null) longestStreakLabel.setText(String.valueOf(currentUser.getLongestStreak()));
        if (questionsAttemptedLabel != null) {
            int count = currentUser.getAttemptedQuestions() != null ? currentUser.getAttemptedQuestions().size() : 0;
            questionsAttemptedLabel.setText(String.valueOf(count));
        }

        if (dailyGoalField != null) dailyGoalField.setText(String.valueOf(currentUser.getQuestionsPerDay()));

        if (accountStatusLabel != null) {
            String status = currentUser.getAccountStatus() != null ? currentUser.getAccountStatus().toString() : "ACTIVE";
            accountStatusLabel.setText(status);
        }

        loadCreatedQuestions();
    }

    private void loadCreatedQuestions() {
        if (createdQuestionsContainer == null) return;
        createdQuestionsContainer.getChildren().clear();

        User currentUser = Facade.getInstance().getCurrentUser();
        if (!(currentUser instanceof Contributor)) return;

        Contributor contributor = (Contributor) currentUser;
        ArrayList<String> createdIds = contributor.getCreatedQuestions();

        if (createdIds == null || createdIds.isEmpty()) {
            Label empty = new Label("No questions created yet.");
            empty.getStyleClass().add("dashboard-table-row");
            createdQuestionsContainer.getChildren().add(empty);
            return;
        }


        ArrayList<Question> allQuestions = Facade.getInstance().getAllQuestions();
        boolean anyFound = false;

        for (String id : createdIds) {
            Question match = null;
            for (Question q : allQuestions) {
                if (q.getQuestionId().equals(id)) {
                    match = q;
                    break;
                }
            }
            
            if (match == null) continue;
            anyFound = true;

            Question finalQ = match;
            VBox card = new VBox(5);
            card.getStyleClass().add("dashboard-card");
            card.setStyle("-fx-border-color: #2e3545; -fx-border-radius: 6px; -fx-padding: 10px;");

            Label title = new Label(finalQ.getName());
            title.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff; -fx-font-size: 14px;");

            Label meta = new Label(finalQ.getDifficulty() + " | " + finalQ.getQuestionType() + " | " + finalQ.getCourse());
            meta.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 12px;");

            HBox actions = new HBox(8);

            Button viewBtn = new Button("View");
            viewBtn.getStyleClass().add("dashboard-secondary-button");
            viewBtn.setOnAction(e -> {
                Facade.getInstance().setSelectedQuestion(finalQ);
                try {
                    App.setRoot("question-detail");
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });

            Button deleteBtn = new Button("Delete");
            deleteBtn.getStyleClass().add("dashboard-secondary-button");
            deleteBtn.setStyle("-fx-background-color: #7f1d1d; -fx-text-fill: #fca5a5;");
            deleteBtn.setOnAction(e -> {
                boolean deleted = Facade.getInstance().deleteQuestion(finalQ);
                if (deleted) {
                    Facade.getInstance().saveAll();
                    setFeedback("Question \"" + finalQ.getName() + "\" deleted.");
                    loadCreatedQuestions();
                    if (questionsCreatedLabel != null) {
                        Contributor c = (Contributor) Facade.getInstance().getCurrentUser();
                        int count = c.getCreatedQuestions() != null ? c.getCreatedQuestions().size() : 0;
                        questionsCreatedLabel.setText(String.valueOf(count));
                    }
                } else {
                    setFeedback("Could not delete question.");
                }
            });

            actions.getChildren().addAll(viewBtn, deleteBtn);
            card.getChildren().addAll(title, meta, actions);
            createdQuestionsContainer.getChildren().add(card);
        }

        if (!anyFound) {
            Label empty = new Label("No questions found.");
            empty.getStyleClass().add("dashboard-table-row");
            createdQuestionsContainer.getChildren().add(empty);
        }
    }

    @FXML
    private void handleSaveSettings() {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String goalText = dailyGoalField != null ? dailyGoalField.getText().trim() : "";
        try {
            int goal = Integer.parseInt(goalText);
            if (goal < 1 || goal > 50) {
                setFeedback("Daily goal must be between 1 and 50.");
                return;
            }
            currentUser.setQuestionsPerDay(goal);
        } catch (NumberFormatException e) {
            setFeedback("Please enter a valid number for daily goal.");
            return;
        }

        if (currentUser instanceof Contributor) {
            String degree = degreeField != null ? degreeField.getText().trim() : "";
            ((Contributor) currentUser).setDegree(degree);
            if (degreeDisplayLabel != null) {
                degreeDisplayLabel.setText(degree.isBlank() ? "No degree set" : degree);
            }
        }

        Facade.getInstance().saveAll();
        setFeedback("Settings saved.");
    }

    @FXML
    private void handleDashboardNav() throws IOException {
        App.setRoot("dashboard");
    }

    @FXML
    private void handleQuestionsNav() throws IOException {
        App.setRoot("questions");
    }

    @FXML
    private void handleProfileNav() throws IOException {
        App.setRoot("profile-settings");
    }

    @FXML
    private void handleCreateQuestionNav() throws IOException {
        App.setRoot("create-question");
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
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    private void setFeedback(String msg) {
        if (settingsFeedbackLabel != null) settingsFeedbackLabel.setText(msg);
        if (pageFeedbackLabel != null) pageFeedbackLabel.setText(msg);
    }
}