package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.SearchCriteria;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class QuestionsController {

    @FXML
    private TextField searchField;

    @FXML
    private VBox questionListContainer;

    @FXML
    private Label feedbackLabel;

    private ArrayList<Question> currentQuestions = new ArrayList<>();

    @FXML
    private Label navUsernameLabel;

    @FXML
    private Button adminNavButton;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();
        if (navUsernameLabel != null && currentUser != null && currentUser.getUsername() != null) {
            navUsernameLabel.setText(currentUser.getUsername());
        }
        if (adminNavButton != null) {
            boolean isAdmin = currentUser != null && currentUser.isAdmin();
            adminNavButton.setVisible(isAdmin);
            adminNavButton.setManaged(isAdmin);
        }
        String pendingSearchKeyword = Facade.getInstance().consumePendingQuestionSearchKeyword();
        if (pendingSearchKeyword != null && !pendingSearchKeyword.isBlank()) {
            if (searchField != null) {
                searchField.setText(pendingSearchKeyword);
            }
            handleSearch();
        } else {
            loadAllQuestions();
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
    private void handleQuestionsNav() {
        // Already on questions — no-op
    }

    @FXML
    private void handleProfileNav() throws IOException {
        App.setRoot("profile-settings");
    }

    @FXML
    private void handleAdminNav() throws IOException {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null || !currentUser.isAdmin()) {
            feedbackLabel.setText("Admin panel is only available to admins.");
            return;
        }
        App.setRoot("admin-panel");
    }

    @FXML
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    // kept for backward compatibility with any FXML that may still reference them
    @FXML
    private void goToDashboard() throws IOException {
        handleDashboardNav();
    }

    @FXML
    private void goToHome() throws IOException {
        Facade.getInstance().shutdown();
        App.setRoot("home");
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField != null ? searchField.getText().trim() : "";
        if (keyword.isEmpty()) {
            loadAllQuestions();
            return;
        }

        currentQuestions = Facade.getInstance().searchQuestions(new SearchCriteria(keyword, null, null, null));
        renderQuestions();
        feedbackLabel.setText("Showing " + currentQuestions.size() + " result(s) for \"" + keyword + "\".");
    }

    @FXML
    private void clearSearch() {
        if (searchField != null) {
            searchField.clear();
        }
        loadAllQuestions();
    }

    private void loadAllQuestions() {
        currentQuestions = Facade.getInstance().getAllQuestions();
        renderQuestions();
        feedbackLabel.setText("Loaded " + currentQuestions.size() + " question(s).");
    }

    private void renderQuestions() {
        questionListContainer.getChildren().clear();
        if (currentQuestions == null || currentQuestions.isEmpty()) {
            Label emptyLabel = new Label("No questions found.");
            emptyLabel.getStyleClass().add("dashboard-card-title");
            questionListContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Question question : currentQuestions) {
            Button itemButton = new Button(
                    question.getName() + "  |  " + question.getCourse() + "  |  " + question.getDifficulty());
            itemButton.getStyleClass().add("dashboard-list-button");
            itemButton.setMaxWidth(Double.MAX_VALUE);
            itemButton.setOnAction(event -> openQuestion(question));
            questionListContainer.getChildren().add(itemButton);
        }
    }

    private void openQuestion(Question question) {
        Facade.getInstance().setSelectedQuestion(question);
        try {
            App.setRoot("question-detail");
        } catch (IOException e) {
            feedbackLabel.setText("Unable to open question detail page.");
        }
    }
}
