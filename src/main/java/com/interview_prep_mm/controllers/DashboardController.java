package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

public class DashboardController {

    @FXML
    private Label navUsernameLabel;

    @FXML
    private Label greetingLabel;

    @FXML
    private Label subGreetingLabel;

    @FXML
    private Label currentStreakLabel;

    @FXML
    private Label longestStreakLabel;

    @FXML
    private Label dailyGoalLabel;

    @FXML
    private Label questionsSolvedLabel;

    @FXML
    private Label challengeTitleLabel;

    @FXML
    private Label challengeDescriptionLabel;

    @FXML
    private Button bookmarkOneButton;

    @FXML
    private Button bookmarkTwoButton;

    @FXML
    private Button bookmarkThreeButton;

    @FXML
    private Button adminNavButton;

    @FXML
    private Label recentRowOneLabel;

    @FXML
    private Label recentRowTwoLabel;

    @FXML
    private Label recentRowThreeLabel;

    @FXML
    private Label actionFeedbackLabel;

    @FXML
    private Button createQuestionButton;

    @FXML
    private Button myQuestionsNavButton;

    @FXML
    private TextField searchField;

    @FXML 
    private ImageView navLogoImageView;

    private ArrayList<Question> bookmarkedQuestions = new ArrayList<>();

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();
        String username = "User";

        if (currentUser != null && currentUser.getUsername() != null && !currentUser.getUsername().isBlank()) {
            username = currentUser.getUsername();
        }


        
        if (navUsernameLabel != null) {
            navUsernameLabel.setText(username);
            if (navLogoImageView != null) {
             var logoUrl = App.class.getResource("/images/MethodMenLogo.png");
             if (logoUrl != null) {
            navLogoImageView.setImage(new Image(logoUrl.toExternalForm()));
    }
}
        }

        if (currentUser instanceof Contributor) {
            if (createQuestionButton != null) {
                createQuestionButton.setVisible(true);
                createQuestionButton.setManaged(true);
            }
            if (myQuestionsNavButton != null) {
                myQuestionsNavButton.setVisible(true);
                myQuestionsNavButton.setManaged(true);
            }
        }

        if (adminNavButton != null) {
            boolean isAdmin = currentUser != null && currentUser.isAdmin();
            adminNavButton.setVisible(isAdmin);
            adminNavButton.setManaged(isAdmin);
        }

        if (greetingLabel != null) {
            greetingLabel.setText("Good morning, " + username);
        }

        if (subGreetingLabel != null) {
            subGreetingLabel.setText("Keep up your streak. You are doing great.");
        }

        if (currentUser != null) {
            if (currentStreakLabel != null) {
                currentStreakLabel.setText(currentUser.getCurrentStreak() + " days");
            }
            if (longestStreakLabel != null) {
                longestStreakLabel.setText(currentUser.getLongestStreak() + " days");
            }
            if (dailyGoalLabel != null) {
                dailyGoalLabel.setText(currentUser.getCurrentProgress() + " / "
                        + currentUser.getQuestionsPerDay() + " questions");
            }
            if (questionsSolvedLabel != null) {
                HashMap<String, Integer> attempted = currentUser.getAttemptedQuestions();
                int attemptedCount = attempted != null ? attempted.size() : 0;
                questionsSolvedLabel.setText(String.valueOf(attemptedCount));
            }
        }

        Question dailyQuestion = Facade.getInstance().getDailyQuestion();
        if (dailyQuestion != null) {
            challengeTitleLabel.setText(dailyQuestion.getName());
            challengeDescriptionLabel.setText(dailyQuestion.getDescription());
        }

        refreshBookmarks();
        populateRecentActivity();
    }

    private void refreshBookmarks() {
        bookmarkedQuestions = Facade.getInstance().getBookmarkedQuestions();

        setBookmarkButton(bookmarkOneButton, 0);
        setBookmarkButton(bookmarkTwoButton, 1);
        setBookmarkButton(bookmarkThreeButton, 2);
    }

    private void setBookmarkButton(Button button, int index) {
        if (button == null) {
            return;
        }
        if (bookmarkedQuestions != null && index < bookmarkedQuestions.size()) {
            button.setText(bookmarkedQuestions.get(index).getName());
            button.setWrapText(true);
            button.setTextOverrun(OverrunStyle.CLIP);
            button.setPrefHeight(Region.USE_COMPUTED_SIZE);
            button.setMinHeight(Region.USE_PREF_SIZE);
            button.setDisable(false);
        } else {
            button.setText("No bookmarks yet");
            button.setWrapText(true);
            button.setTextOverrun(OverrunStyle.CLIP);
            button.setPrefHeight(Region.USE_COMPUTED_SIZE);
            button.setMinHeight(Region.USE_PREF_SIZE);
            button.setDisable(true);
        }
    }

    private void populateRecentActivity() {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null || currentUser.getAttemptedQuestions() == null || currentUser.getAttemptedQuestions().isEmpty()) {
            recentRowOneLabel.setText("No activity yet");
            recentRowTwoLabel.setText("");
            recentRowThreeLabel.setText("");
            return;
        }

        ArrayList<String> attemptedIds = new ArrayList<>(currentUser.getAttemptedQuestions().keySet());
        ArrayList<Question> allQuestions = Facade.getInstance().getAllQuestions();
        ArrayList<String> rows = new ArrayList<>();

        for (String id : attemptedIds) {
            for (Question question : allQuestions) {
                if (question.getQuestionId().equals(id)) {
                    int attempts = currentUser.getAttemptedQuestions().get(id);
                    rows.add(question.getName() + "   " + question.getCourse() + "   "
                            + question.getDifficulty() + "   Attempted x" + attempts);
                    break;
                }
            }
            if (rows.size() == 3) {
                break;
            }
        }

        recentRowOneLabel.setText(rows.size() > 0 ? rows.get(0) : "No activity yet");
        recentRowTwoLabel.setText(rows.size() > 1 ? rows.get(1) : "");
        recentRowThreeLabel.setText(rows.size() > 2 ? rows.get(2) : "");
    }

    @FXML
    private void handleCreateQuestionNav() throws IOException {
        App.setRoot("create-question");
    }

    @FXML
    private void handleMyQuestionsNav() throws IOException {
        App.setRoot("contributor-dashboard");
    }

    @FXML
    private void handleDashboardNav() {
        setFeedback("You are already on Dashboard.");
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
    private void handleAdminNav() throws IOException {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null || !currentUser.isAdmin()) {
            setFeedback("Admin panel is only available to admins.");
            return;
        }
        App.setRoot("admin-panel");
    }

    @FXML
    private void handleSearch() throws IOException {
        String keyword = searchField != null ? searchField.getText().trim() : "";
        if (keyword.isEmpty()) {
            setFeedback("Enter a keyword to search questions.");
            return;
        }

        Facade.getInstance().setPendingQuestionSearchKeyword(keyword);
        App.setRoot("questions");
    }

    @FXML
    private void handleStartChallenge() throws IOException {
        Question dailyQuestion = Facade.getInstance().getDailyQuestion();
        if (dailyQuestion == null) {
            setFeedback("No daily challenge is currently available.");
            return;
        }
        Facade.getInstance().setSelectedQuestion(dailyQuestion);
        App.setRoot("question-detail");
    }

    @FXML
    private void handleViewAllBookmarks() throws IOException {
        // TODO: navigate to a dedicated bookmarks page once it is built
        App.setRoot("questions");
    }

    @FXML
    private void openBookmarkOne() {
        openBookmarkAt(0);
    }

    @FXML
    private void openBookmarkTwo() {
        openBookmarkAt(1);
    }

    @FXML
    private void openBookmarkThree() {
        openBookmarkAt(2);
    }

    private void openBookmarkAt(int index) {
        if (bookmarkedQuestions == null || index >= bookmarkedQuestions.size()) {
            setFeedback("Bookmark not available.");
            return;
        }
        Question selected = bookmarkedQuestions.get(index);
        Facade.getInstance().setSelectedQuestion(selected);
        try {
            App.setRoot("question-detail");
        } catch (IOException e) {
            setFeedback("Unable to open bookmark: " + selected.getName());
        }
    }

    private void setFeedback(String message) {
        if (actionFeedbackLabel != null) {
            actionFeedbackLabel.setText(message);
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        Facade.getInstance().shutdown();
        App.setRoot("home");
    }
}