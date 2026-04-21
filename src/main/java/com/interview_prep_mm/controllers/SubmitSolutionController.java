package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.Solution;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class SubmitSolutionController {

    @FXML
    private Label questionNameLabel;

    @FXML
    private Label questionMetaLabel;

    @FXML
    private TextArea solutionContentArea;

    @FXML
    private TextField codeFileField;

    @FXML
    private TextField imagePathField;

    @FXML
    private Label feedbackLabel;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        loadQuestionContext();
    }

    private void loadQuestionContext() {
        Question question = Facade.getInstance().getSelectedQuestion();
        if (question == null) {
            questionNameLabel.setText("No question selected");
            questionMetaLabel.setText("Choose a question first.");
            return;
        }

        questionNameLabel.setText(question.getName());
        questionMetaLabel.setText(question.getCourse() + "  |  " + question.getDifficulty()
                + "  |  " + question.getQuestionType());
    }

    @FXML
    private void handleSubmitSolution() {
        Question question = Facade.getInstance().getSelectedQuestion();
        if (question == null) {
            feedbackLabel.setText("No question selected.");
            return;
        }

        String content = solutionContentArea != null ? solutionContentArea.getText().trim() : "";
        String codeFile = codeFileField != null ? codeFileField.getText().trim() : "";
        String imagePath = imagePathField != null ? imagePathField.getText().trim() : "";

        if (content.isEmpty()) {
            feedbackLabel.setText("Solution content is required.");
            return;
        }

        Solution created = Facade.getInstance().submitSolution(
                question,
                content,
                codeFile.isBlank() ? null : codeFile,
                imagePath.isBlank() ? null : imagePath);

        if (created == null) {
            feedbackLabel.setText("Unable to submit solution. Make sure you are logged in.");
            return;
        }

        Facade.getInstance().saveAll();
        feedbackLabel.setText("Solution submitted successfully.");
        if (solutionContentArea != null) {
            solutionContentArea.clear();
        }
        if (codeFileField != null) {
            codeFileField.clear();
        }
        if (imagePathField != null) {
            imagePathField.clear();
        }
    }

    @FXML
    private void goBackToQuestionDetail() throws IOException {
        App.setRoot("question-detail");
    }

    @FXML
    private void goToQuestions() throws IOException {
        App.setRoot("questions");
    }
}
