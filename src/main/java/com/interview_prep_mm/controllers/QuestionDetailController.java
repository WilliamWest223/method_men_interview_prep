package com.interview_prep_mm.controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Comment;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.Solution;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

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
    private Label questionVoteScoreLabel;

    @FXML
    private VBox questionCommentsContainer;

    @FXML
    private TextField questionCommentField;

    @FXML
    private VBox solutionsContainer;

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
            solutionCountLabel.setText("Solutions: 0");
            if (bookmarkButton != null) bookmarkButton.setVisible(false);
            if (questionVoteScoreLabel != null) questionVoteScoreLabel.setText("Score: 0");
            if (questionCommentsContainer != null) questionCommentsContainer.getChildren().clear();
            if (solutionsContainer != null) solutionsContainer.getChildren().clear();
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

        if (questionVoteScoreLabel != null) {
            questionVoteScoreLabel.setText("Score: " + selected.getVoteScore());
        }

        renderQuestionComments(selected);
        renderSolutions(selected);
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
        com.interview_prep_mm.model.User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.isAdmin()) {
            App.setRoot("admin-panel");
        } else {
            App.setRoot("dashboard");
        }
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
    private void handleStartChallenge() throws IOException {
        App.setRoot("submit-solution");
    }

    private void renderQuestionComments(Question question) {
        if (questionCommentsContainer == null) return;
        questionCommentsContainer.getChildren().clear();
        if (question.getComments() == null || question.getComments().isEmpty()) {
            questionCommentsContainer.getChildren().add(new Label("No comments yet."));
            return;
        }

        for (Comment c : question.getComments()) {
            VBox commentBox = createCommentBox(c);
            questionCommentsContainer.getChildren().add(commentBox);
        }
    }

    private VBox createCommentBox(Comment c) {
        VBox box = new VBox(5.0);
        box.setStyle("-fx-padding: 10; -fx-background-color: #2a2a2a; -fx-background-radius: 5;");
        
        HBox header = new HBox(10.0);
        Label authorLabel = new Label(c.getAuthor() != null ? c.getAuthor().getUsername() : "Unknown");
        authorLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff;");
        Label dateLabel = new Label(c.getCreatedAt() != null ? c.getCreatedAt().toString() : "");
        dateLabel.setStyle("-fx-text-fill: #aaaaaa;");
        header.getChildren().addAll(authorLabel, dateLabel);

        Label contentLabel = new Label(c.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-text-fill: #e0e0e0;");

        HBox voteBox = new HBox(5.0);
        voteBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label scoreLabel = new Label("Score: " + c.getVoteScore());
        scoreLabel.setStyle("-fx-text-fill: #aaaaaa;");
        Button upBtn = new Button("Upvote");
        upBtn.getStyleClass().add("dashboard-secondary-button");
        upBtn.setStyle("-fx-font-size: 10px; -fx-padding: 2 5;");
        Button downBtn = new Button("Downvote");
        downBtn.getStyleClass().add("dashboard-secondary-button");
        downBtn.setStyle("-fx-font-size: 10px; -fx-padding: 2 5;");

        upBtn.setOnAction(e -> {
            if (Facade.getInstance().getCurrentUser() != null) {
                c.upvote(Facade.getInstance().getCurrentUser());
                Facade.getInstance().saveAll();
                scoreLabel.setText("Score: " + c.getVoteScore());
            }
        });

        downBtn.setOnAction(e -> {
            if (Facade.getInstance().getCurrentUser() != null) {
                c.downvote(Facade.getInstance().getCurrentUser());
                Facade.getInstance().saveAll();
                scoreLabel.setText("Score: " + c.getVoteScore());
            }
        });

        voteBox.getChildren().addAll(scoreLabel, upBtn, downBtn);
        box.getChildren().addAll(header, contentLabel, voteBox);
        return box;
    }

    private void renderSolutions(Question question) {
        if (solutionsContainer == null) return;
        solutionsContainer.getChildren().clear();
        ArrayList<Solution> solutions = question.getSolutions();
        if (solutions == null || solutions.isEmpty()) {
            solutionsContainer.getChildren().add(new Label("No solutions submitted yet."));
            return;
        }

        for (Solution s : solutions) {
            VBox solBox = new VBox(10.0);
            solBox.getStyleClass().add("dashboard-card");

            HBox header = new HBox(10.0);
            Label authorLabel = new Label("Author: " + (s.getAuthor() != null ? s.getAuthor().getUsername() : "Unknown"));
            authorLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff;");
            Label dateLabel = new Label(s.getSubmittedAt() != null ? s.getSubmittedAt().toString() : "");
            dateLabel.setStyle("-fx-text-fill: #aaaaaa;");
            header.getChildren().addAll(authorLabel, dateLabel);

            Label contentLabel = new Label(s.getContent());
            contentLabel.setWrapText(true);
            contentLabel.setStyle("-fx-text-fill: #e0e0e0;");

            solBox.getChildren().addAll(header, contentLabel);

            if (s.getCodeFile() != null && !s.getCodeFile().isBlank()) {
                TextArea codeArea = new TextArea();
                codeArea.setEditable(false);
                codeArea.setPrefHeight(100.0);
                codeArea.setStyle("-fx-font-family: monospace;");
                try {
                    Path path = Paths.get(s.getCodeFile());
                    if (Files.exists(path) && !Files.isDirectory(path)) {
                        String codeContent = Files.readString(path);
                        if (codeContent.length() > 5000) {
                            codeContent = codeContent.substring(0, 5000) + "\n\n... (file too large, truncated)";
                        }
                        codeArea.setText(codeContent);
                        solBox.getChildren().add(codeArea);
                    }
                } catch (Exception ignored) { }
            }

            if (s.getImagePath() != null && !s.getImagePath().isBlank()) {
                try {
                    File file = new File(s.getImagePath());
                    if (file.exists() && !file.isDirectory()) {
                        ImageView imgView = new ImageView(new Image(file.toURI().toString(), true));
                        imgView.setFitWidth(400);
                        imgView.setPreserveRatio(true);
                        solBox.getChildren().add(imgView);
                    }
                } catch (Exception ignored) { }
            }

            HBox voteBox = new HBox(10.0);
            voteBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            Label scoreLabel = new Label("Score: " + s.getVoteScore());
            scoreLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #ffffff;");
            Button upBtn = new Button("Upvote");
            upBtn.getStyleClass().add("dashboard-secondary-button");
            Button downBtn = new Button("Downvote");
            downBtn.getStyleClass().add("dashboard-secondary-button");

            upBtn.setOnAction(e -> {
                if (Facade.getInstance().getCurrentUser() != null) {
                    s.upvote(Facade.getInstance().getCurrentUser());
                    Facade.getInstance().saveAll();
                    scoreLabel.setText("Score: " + s.getVoteScore());
                }
            });

            downBtn.setOnAction(e -> {
                if (Facade.getInstance().getCurrentUser() != null) {
                    s.downvote(Facade.getInstance().getCurrentUser());
                    Facade.getInstance().saveAll();
                    scoreLabel.setText("Score: " + s.getVoteScore());
                }
            });
            voteBox.getChildren().addAll(scoreLabel, upBtn, downBtn);
            solBox.getChildren().add(voteBox);

            VBox commentsSection = new VBox(5.0);
            Label commentTitle = new Label("Comments");
            commentTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #aaaaaa;");
            VBox commentsContainer = new VBox(5.0);
            
            Runnable refreshSolComments = () -> {
                commentsContainer.getChildren().clear();
                if (s.getComments() != null) {
                    for (Comment c : s.getComments()) {
                        commentsContainer.getChildren().add(createCommentBox(c));
                    }
                }
            };
            refreshSolComments.run();

            HBox addCommentBox = new HBox(10.0);
            TextField commentField = new TextField();
            commentField.setPromptText("Add a comment to this solution...");
            HBox.setHgrow(commentField, Priority.ALWAYS);
            Button postBtn = new Button("Post");
            postBtn.getStyleClass().add("primary-button");
            postBtn.setOnAction(e -> {
                if (Facade.getInstance().getCurrentUser() != null && !commentField.getText().trim().isEmpty()) {
                    Comment newComment = new Comment(Facade.getInstance().getCurrentUser(), commentField.getText().trim(), LocalDate.now(), 0, 0);
                    s.addComment(newComment);
                    Facade.getInstance().saveAll();
                    commentField.clear();
                    refreshSolComments.run();
                }
            });
            addCommentBox.getChildren().addAll(commentField, postBtn);

            commentsSection.getChildren().addAll(commentTitle, commentsContainer, addCommentBox);
            solBox.getChildren().add(commentsSection);

            solutionsContainer.getChildren().add(solBox);
        }
    }

    @FXML
    private void handleQuestionUpvote() {
        Question selected = Facade.getInstance().getSelectedQuestion();
        if (selected != null && Facade.getInstance().getCurrentUser() != null) {
            selected.upvote(Facade.getInstance().getCurrentUser());
            Facade.getInstance().saveAll();
            questionVoteScoreLabel.setText("Score: " + selected.getVoteScore());
        }
    }

    @FXML
    private void handleQuestionDownvote() {
        Question selected = Facade.getInstance().getSelectedQuestion();
        if (selected != null && Facade.getInstance().getCurrentUser() != null) {
            selected.downvote(Facade.getInstance().getCurrentUser());
            Facade.getInstance().saveAll();
            questionVoteScoreLabel.setText("Score: " + selected.getVoteScore());
        }
    }

    @FXML
    private void handlePostQuestionComment() {
        Question selected = Facade.getInstance().getSelectedQuestion();
        if (selected != null && Facade.getInstance().getCurrentUser() != null && !questionCommentField.getText().trim().isEmpty()) {
            Comment newComment = new Comment(Facade.getInstance().getCurrentUser(), questionCommentField.getText().trim(), LocalDate.now(), 0, 0);
            selected.addComment(newComment);
            Facade.getInstance().saveAll();
            questionCommentField.clear();
            renderQuestionComments(selected);
        }
    }
}
