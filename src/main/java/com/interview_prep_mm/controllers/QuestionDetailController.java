package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.Solution;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class QuestionDetailController {

    @FXML
    private Label navUsernameLabel;

    @FXML
    private Label questionNameLabel;

    @FXML
    private Label questionMetaLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label tagsLabel;

    @FXML
    private Label hintsLabel;

    @FXML
    private Label solutionCountLabel;

    @FXML
    private Label feedbackLabel;

    @FXML
    private Button bookmarkButton;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        if (navUsernameLabel != null && Facade.getInstance().getCurrentUser() != null) {
            String username = Facade.getInstance().getCurrentUser().getUsername();
            if (username != null) navUsernameLabel.setText(username);
        }
        loadSelectedQuestion();
    }

    private void loadSelectedQuestion() {
        Question selected = Facade.getInstance().getSelectedQuestion();
        if (selected == null) {
            questionNameLabel.setText("No question selected");
            questionMetaLabel.setText("");
            descriptionLabel.setText("Return to the question list and choose a question.");
            tagsLabel.setText("");
            hintsLabel.setText("");
            hintsLabel.setText("");
            solutionCountLabel.setText("Solutions: 0");
            if (bookmarkButton != null) bookmarkButton.setVisible(false);
            return;
        }
        if (bookmarkButton != null) {
            bookmarkButton.setVisible(true);
            updateBookmarkButton(selected);
        }

        questionNameLabel.setText(selected.getName());
        questionMetaLabel.setText(selected.getCourse() + "  |  " + selected.getDifficulty() + "  |  "
                + selected.getQuestionType() + "  |  " + selected.getGoalTime() + " min");
        descriptionLabel.setText(selected.getDescription() != null ? selected.getDescription() : "");
        tagsLabel.setText("Tags: " + toCommaList(selected.getTags()));
        hintsLabel.setText("Hints: " + toCommaList(selected.getHints()));

        ArrayList<Solution> solutions = selected.getSolutions();
        int count = solutions != null ? solutions.size() : 0;
        solutionCountLabel.setText("Solutions: " + count);
    }

    private String toCommaList(ArrayList<String> items) {
        if (items == null || items.isEmpty()) {
            return "None";
        }
        return String.join(", ", items);
    }

    private void updateBookmarkButton(Question question) {
        if (Facade.getInstance().getCurrentUser() != null && bookmarkButton != null) {
            java.util.ArrayList<String> bookmarks = Facade.getInstance().getCurrentUser().getBookmarkedQuestions();
            if (bookmarks != null && bookmarks.contains(question.getQuestionId())) {
                bookmarkButton.setText("Remove Bookmark");
            } else {
                bookmarkButton.setText("Bookmark");
            }
        }
    }

    @FXML
    private void handleBookmarkToggle() {
        Question selected = Facade.getInstance().getSelectedQuestion();
        if (selected == null || Facade.getInstance().getCurrentUser() == null) return;
        
        java.util.ArrayList<String> bookmarks = Facade.getInstance().getCurrentUser().getBookmarkedQuestions();
        if (bookmarks != null && bookmarks.contains(selected.getQuestionId())) {
            Facade.getInstance().removeBookmark(selected);
        } else {
            Facade.getInstance().bookmarkQuestion(selected);
        }
        Facade.getInstance().saveAll();
        updateBookmarkButton(selected);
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
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    @FXML
    private void goBackToQuestions() throws IOException {
        App.setRoot("questions");
    }

    @FXML
    private void goToDashboard() throws IOException {
        App.setRoot("dashboard");
    }

    @FXML
    private void handleStartChallenge() throws IOException {
        App.setRoot("submit-solution");
    }
}
