package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class ContributorDashboardController {

    @FXML private Label navUsernameLabel;
    @FXML private VBox myQuestionsContainer;
    @FXML private Label feedbackLabel;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) return;

        if (navUsernameLabel != null) {
            navUsernameLabel.setText(currentUser.getUsername());
        }

        loadMyQuestions(currentUser);
    }

    private void loadMyQuestions(User currentUser) {
        if (myQuestionsContainer == null) return;
        myQuestionsContainer.getChildren().clear();

        ArrayList<Question> questions = Facade.getInstance().getQuestionsCreatedByUser(currentUser);
        if (questions == null || questions.isEmpty()) {
            Label empty = new Label("You have not created any questions yet. Use the Create Question button above.");
            empty.getStyleClass().add("dashboard-feedback");
            myQuestionsContainer.getChildren().add(empty);
            return;
        }

        for (Question q : questions) {
            VBox card = new VBox(4);
            card.getStyleClass().add("dashboard-card");

            Label title = new Label(q.getName());
            title.getStyleClass().add("dashboard-card-value");

            Label meta = new Label(q.getDifficulty() + " | " + q.getQuestionType() + " | " + q.getCourse());
            meta.getStyleClass().add("dashboard-card-title");

            Button viewBtn = new Button("View");
            viewBtn.getStyleClass().add("dashboard-secondary-button");
            viewBtn.setOnAction(e -> {
                Facade.getInstance().setSelectedQuestion(q);
                try {
                    App.setRoot("question-detail");
                } catch (IOException ex) {
                    setFeedback("Unable to open question: " + q.getName());
                }
            });

            Button deleteBtn = new Button("Delete");
            deleteBtn.getStyleClass().add("dashboard-secondary-button");
            deleteBtn.setOnAction(e -> {
                boolean deleted = Facade.getInstance().deleteQuestion(q);
                if (deleted) {
                    Facade.getInstance().saveAll();
                    loadMyQuestions(Facade.getInstance().getCurrentUser());
                    setFeedback("Deleted: " + q.getName());
                } else {
                    setFeedback("Could not delete: " + q.getName());
                }
            });

            javafx.scene.layout.HBox actions = new javafx.scene.layout.HBox(8, viewBtn, deleteBtn);
            card.getChildren().addAll(title, meta, actions);
            myQuestionsContainer.getChildren().add(card);
        }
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
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    private void setFeedback(String message) {
        if (feedbackLabel != null) feedbackLabel.setText(message);
    }
}
