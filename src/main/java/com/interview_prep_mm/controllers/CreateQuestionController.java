package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;
import com.interview_prep_mm.model.Topic;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CreateQuestionController {

    @FXML private TextField nameField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<QuestionType> questionTypeBox;
    @FXML private ComboBox<Difficulty> difficultyBox;
    @FXML private ComboBox<Course> courseBox;
    @FXML private TextField goalTimeField;
    @FXML private TextField tagsField;
    @FXML private TextField hintsField;
    @FXML private TextField topicsField;
    @FXML private Label feedbackLabel;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        questionTypeBox.getItems().setAll(QuestionType.values());
        difficultyBox.getItems().setAll(Difficulty.values());
        courseBox.getItems().setAll(Course.values());
        questionTypeBox.setValue(QuestionType.FREE_RESPONSE);
        difficultyBox.setValue(Difficulty.MEDIUM);
        courseBox.setValue(Course.OTHER);
    }

    @FXML
    private void handleCreateQuestion() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        QuestionType type = questionTypeBox.getValue();
        Difficulty difficulty = difficultyBox.getValue();
        Course course = courseBox.getValue();
        String goalTimeText = goalTimeField.getText().trim();

        if (name.isEmpty()) {
            feedbackLabel.setText("Question name is required.");
            return;
        }
        if (description.isEmpty()) {
            feedbackLabel.setText("Description is required.");
            return;
        }
        if (type == null) {
            feedbackLabel.setText("Question type is required.");
            return;
        }
        if (difficulty == null) {
            feedbackLabel.setText("Difficulty is required.");
            return;
        }
        if (course == null) {
            feedbackLabel.setText("Course is required.");
            return;
        }

        int goalTime = 15;
        if (!goalTimeText.isEmpty()) {
            try {
                goalTime = Integer.parseInt(goalTimeText);
                if (goalTime <= 0) {
                    feedbackLabel.setText("Goal time must be a positive number.");
                    return;
                }
            } catch (NumberFormatException e) {
                feedbackLabel.setText("Goal time must be a valid whole number.");
                return;
            }
        }

        ArrayList<String> tags = parseCommaSeparated(tagsField.getText());
        ArrayList<String> hints = parseCommaSeparated(hintsField.getText());
        ArrayList<Topic> topics = parseTopics(topicsField.getText());

        Question created = Facade.getInstance().createQuestion(
                name, description, type, tags, hints, difficulty, goalTime, course, topics);

        if (created == null) {
            feedbackLabel.setText("Failed to create question. Make sure you are logged in as a Contributor.");
            return;
        }

        Facade.getInstance().saveAll();
        feedbackLabel.setText("Question \"" + created.getName() + "\" created successfully.");
        clearForm();
    }

    private ArrayList<String> parseCommaSeparated(String text) {
        ArrayList<String> result = new ArrayList<>();
        if (text == null || text.isBlank()) return result;
        for (String part : text.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result;
    }

    private ArrayList<Topic> parseTopics(String text) {
        ArrayList<Topic> result = new ArrayList<>();
        if (text == null || text.isBlank()) return result;
        for (String part : text.split(",")) {
            String trimmed = part.trim().toUpperCase().replace(" ", "_");
            try {
                result.add(Topic.valueOf(trimmed));
            } catch (IllegalArgumentException ignored) {
                // skip unrecognized topic names
            }
        }
        return result;
    }

    private void clearForm() {
        nameField.clear();
        descriptionArea.clear();
        questionTypeBox.setValue(QuestionType.FREE_RESPONSE);
        difficultyBox.setValue(Difficulty.MEDIUM);
        courseBox.setValue(Course.OTHER);
        goalTimeField.clear();
        tagsField.clear();
        hintsField.clear();
        topicsField.clear();
    }

    @FXML
    private void goToQuestions() throws IOException {
        App.setRoot("questions");
    }

    @FXML
    private void goToDashboard() throws IOException {
        App.setRoot("dashboard");
    }
}
