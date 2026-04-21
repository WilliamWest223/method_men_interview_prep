package com.interview_prep_mm.controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.Solution;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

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
    private TextArea codePreviewArea;

    @FXML
    private ImageView imagePreview;

    @FXML
    private Label feedbackLabel;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        loadQuestionContext();
        setupDragAndDrop(codeFileField);
        setupDragAndDrop(imagePathField);

        codeFileField.textProperty().addListener((obs, oldVal, newVal) -> updateCodePreview(newVal));
        imagePathField.textProperty().addListener((obs, oldVal, newVal) -> updateImagePreview(newVal));
    }

    private void setupDragAndDrop(TextField textField) {
        if (textField == null) return;
        textField.setOnDragOver(event -> {
            if (event.getGestureSource() != textField && event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });

        textField.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                textField.setText(db.getFiles().get(0).getAbsolutePath());
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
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

    private void updateCodePreview(String pathStr) {
        if (pathStr == null || pathStr.isBlank()) {
            codePreviewArea.setVisible(false);
            codePreviewArea.setManaged(false);
            codePreviewArea.setText("");
            return;
        }

        try {
            Path path = Paths.get(pathStr);
            if (Files.exists(path) && !Files.isDirectory(path)) {
                String content = Files.readString(path);
                if (content.length() > 5000) {
                    content = content.substring(0, 5000) + "\n\n... (file too large, truncated)";
                }
                codePreviewArea.setText(content);
                codePreviewArea.setVisible(true);
                codePreviewArea.setManaged(true);
            } else {
                codePreviewArea.setVisible(false);
                codePreviewArea.setManaged(false);
            }
        } catch (Exception e) {
            codePreviewArea.setVisible(false);
            codePreviewArea.setManaged(false);
        }
    }

    private void updateImagePreview(String pathStr) {
        if (pathStr == null || pathStr.isBlank()) {
            imagePreview.setVisible(false);
            imagePreview.setManaged(false);
            imagePreview.setImage(null);
            return;
        }

        try {
            File file = new File(pathStr);
            if (file.exists() && !file.isDirectory()) {
                Image image = new Image(file.toURI().toString(), true);
                imagePreview.setImage(image);
                imagePreview.setVisible(true);
                imagePreview.setManaged(true);
            } else {
                imagePreview.setVisible(false);
                imagePreview.setManaged(false);
            }
        } catch (Exception e) {
            imagePreview.setVisible(false);
            imagePreview.setManaged(false);
        }
    }

    @FXML
    private void handleBrowseCodeFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Code File");
        File file = fileChooser.showOpenDialog(codeFileField.getScene().getWindow());
        if (file != null) {
            codeFileField.setText(file.getAbsolutePath());
        }
    }

    @FXML
    private void handleBrowseImageFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = fileChooser.showOpenDialog(imagePathField.getScene().getWindow());
        if (file != null) {
            imagePathField.setText(file.getAbsolutePath());
        }
    }
}
