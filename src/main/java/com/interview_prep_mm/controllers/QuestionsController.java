package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.SearchCriteria;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class QuestionsController {

    @FXML
    private TextField searchField;

    @FXML
    private VBox questionListContainer;

    @FXML
    private Label feedbackLabel;

    @FXML
    private Label navUsernameLabel;

    @FXML
    private Button adminNavButton;

    private ArrayList<Question> currentQuestions = new ArrayList<>();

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
            searchField.setText(pendingSearchKeyword);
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
        // already on page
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

    @FXML
    private void handleSearch() {
        String keyword = searchField != null ? searchField.getText().trim() : "";
        if (keyword.isEmpty()) {
            loadAllQuestions();
            return;
        }

        currentQuestions = Facade.getInstance().searchQuestions(
                new SearchCriteria(keyword, null, null, null));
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
            VBox emptyCard = new VBox(8.0);
            emptyCard.getStyleClass().add("question-card");

            Label emptyTitle = new Label("No questions found");
            emptyTitle.getStyleClass().add("question-card-title");

            Label emptyText = new Label("Try a different keyword or clear your search.");
            emptyText.getStyleClass().add("question-card-description");
            emptyText.setWrapText(true);

            emptyCard.getChildren().addAll(emptyTitle, emptyText);
            questionListContainer.getChildren().add(emptyCard);
            return;
        }

        for (Question question : currentQuestions) {
            questionListContainer.getChildren().add(buildQuestionCard(question));
        }
    }

    private VBox buildQuestionCard(Question question) {
        VBox card = new VBox(12.0);
        card.getStyleClass().add("question-card");

        HBox headerRow = new HBox(10.0);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(question.getName());
        titleLabel.getStyleClass().add("question-card-title");
        titleLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label difficultyBadge = new Label(question.getDifficulty() != null
                ? question.getDifficulty().toString()
                : "UNKNOWN");
        difficultyBadge.getStyleClass().add("question-badge");
        difficultyBadge.getStyleClass().add(getDifficultyStyleClass(question));

        headerRow.getChildren().addAll(titleLabel, spacer, difficultyBadge);

        HBox metaRow = new HBox(10.0);
        metaRow.setAlignment(Pos.CENTER_LEFT);

        Label courseLabel = new Label("Course: " + safeText(question.getCourse()));
        courseLabel.getStyleClass().add("question-meta");

        Label typeLabel = new Label("Type: " + safeText(question.getQuestionType()));
        typeLabel.getStyleClass().add("question-meta");

        Label timeLabel = new Label("Goal: " + question.getGoalTime() + " min");
        timeLabel.getStyleClass().add("question-meta");

        metaRow.getChildren().addAll(courseLabel, typeLabel, timeLabel);

        Label descriptionLabel = new Label(shorten(question.getDescription(), 180));
        descriptionLabel.getStyleClass().add("question-card-description");
        descriptionLabel.setWrapText(true);

        FlowPane tagsPane = new FlowPane();
        tagsPane.setHgap(8.0);
        tagsPane.setVgap(8.0);

        if (question.getTags() != null && !question.getTags().isEmpty()) {
            for (String tag : question.getTags()) {
                Label tagLabel = new Label("#" + tag);
                tagLabel.getStyleClass().add("question-tag");
                tagsPane.getChildren().add(tagLabel);
            }
        } else {
            Label noTags = new Label("No tags");
            noTags.getStyleClass().add("question-meta");
            tagsPane.getChildren().add(noTags);
        }

        HBox footerRow = new HBox(12.0);
        footerRow.setAlignment(Pos.CENTER_LEFT);

        int solutionCount = question.getSolutions() != null ? question.getSolutions().size() : 0;
        Label solutionsLabel = new Label("Solutions: " + solutionCount);
        solutionsLabel.getStyleClass().add("question-meta");

        Label scoreLabel = new Label("Score: " + question.getVoteScore());
        scoreLabel.getStyleClass().add("question-meta");

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        Button viewButton = new Button("View Question");
        viewButton.getStyleClass().add("primary-button");
        viewButton.setOnAction(event -> openQuestion(question));

        footerRow.getChildren().addAll(solutionsLabel, scoreLabel, footerSpacer, viewButton);

        card.getChildren().addAll(headerRow, metaRow, descriptionLabel, tagsPane, footerRow);

        card.setOnMouseClicked(event -> openQuestion(question));

        return card;
    }

    private String getDifficultyStyleClass(Question question) {
        if (question.getDifficulty() == null) {
            return "question-badge-medium";
        }

        switch (question.getDifficulty()) {
            case EASY:
                return "question-badge-easy";
            case HARD:
                return "question-badge-hard";
            case MEDIUM:
            default:
                return "question-badge-medium";
        }
    }

    private String shorten(String text, int maxLength) {
        if (text == null || text.isBlank()) {
            return "No description available.";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength).trim() + "...";
    }

    private String safeText(Object value) {
        return value == null ? "N/A" : value.toString();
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