package com.interview_prep_mm.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;
import com.interview_prep_mm.model.SearchCriteria;
import com.interview_prep_mm.model.Topic;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.input.MouseEvent;

public class QuestionsController {
    private static final int PAGE_SIZE = 7;
    private static final String ALL_TOPICS = "All Topics";
    private static final String ALL_COURSES = "All Courses";
    private static final String ALL_LEVELS = "All Levels";
    private static final String ALL_TYPES = "All Types";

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

    @FXML
    private ComboBox<String> topicFilterBox;

    @FXML
    private ComboBox<String> courseFilterBox;

    @FXML
    private ComboBox<String> difficultyFilterBox;

    @FXML
    private ComboBox<String> typeFilterBox;

    @FXML
    private HBox activeFiltersContainer;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private Label pageOneLabel;

    @FXML
    private Label pageTwoLabel;

    @FXML
    private Label pageThreeLabel;

    private ArrayList<Question> filteredQuestions = new ArrayList<>();
    private int currentPage = 1;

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

        setupFilterControls();
        String pendingSearchKeyword = Facade.getInstance().consumePendingQuestionSearchKeyword();
        if (pendingSearchKeyword != null && !pendingSearchKeyword.isBlank()) {
            searchField.setText(pendingSearchKeyword);
        }
        loadAllQuestions();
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
        refreshFilteredQuestions(true);
    }

    @FXML
    private void handleFiltersChanged() {
        refreshFilteredQuestions(true);
    }

    @FXML
    private void handlePreviousPage() {
        if (currentPage > 1) {
            currentPage--;
            renderQuestions();
        }
    }

    @FXML
    private void handleNextPage() {
        int totalPages = totalPages();
        if (currentPage < totalPages) {
            currentPage++;
            renderQuestions();
        }
    }

    @FXML
    private void handlePageOne(MouseEvent event) {
        jumpToVisiblePage(0);
    }

    @FXML
    private void handlePageTwo(MouseEvent event) {
        jumpToVisiblePage(1);
    }

    @FXML
    private void handlePageThree(MouseEvent event) {
        jumpToVisiblePage(2);
    }

    @FXML
    private void clearSearch() {
        if (searchField != null) {
            searchField.clear();
        }
        if (topicFilterBox != null) topicFilterBox.setValue(ALL_TOPICS);
        if (courseFilterBox != null) courseFilterBox.setValue(ALL_COURSES);
        if (difficultyFilterBox != null) difficultyFilterBox.setValue(ALL_LEVELS);
        if (typeFilterBox != null) typeFilterBox.setValue(ALL_TYPES);
        refreshFilteredQuestions(true);
    }

    private void loadAllQuestions() {
        refreshFilteredQuestions(true);
    }

    private void setupFilterControls() {
        if (topicFilterBox != null) {
            topicFilterBox.getItems().add(ALL_TOPICS);
            for (Topic topic : Topic.values()) {
                topicFilterBox.getItems().add(formatEnum(topic.name()));
            }
            topicFilterBox.setValue(ALL_TOPICS);
        }
        if (courseFilterBox != null) {
            courseFilterBox.getItems().add(ALL_COURSES);
            for (Course course : Course.values()) {
                courseFilterBox.getItems().add(formatEnum(course.name()));
            }
            courseFilterBox.setValue(ALL_COURSES);
        }
        if (difficultyFilterBox != null) {
            difficultyFilterBox.getItems().add(ALL_LEVELS);
            for (Difficulty difficulty : Difficulty.values()) {
                difficultyFilterBox.getItems().add(formatEnum(difficulty.name()));
            }
            difficultyFilterBox.setValue(ALL_LEVELS);
        }
        if (typeFilterBox != null) {
            typeFilterBox.getItems().add(ALL_TYPES);
            for (QuestionType type : QuestionType.values()) {
                typeFilterBox.getItems().add(formatEnum(type.name()));
            }
            typeFilterBox.setValue(ALL_TYPES);
        }
    }

    private void refreshFilteredQuestions(boolean resetPage) {
        String keyword = searchField != null ? searchField.getText().trim() : "";
        ArrayList<Topic> topics = selectedTopic();
        Course course = selectedCourse();
        Difficulty difficulty = selectedDifficulty();
        QuestionType type = selectedType();

        filteredQuestions = Facade.getInstance().searchQuestions(new SearchCriteria(
                keyword.isBlank() ? null : keyword,
                topics,
                course,
                difficulty));

        if (type != null) {
            filteredQuestions = filteredQuestions.stream()
                    .filter(q -> q.getQuestionType() == type)
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        if (resetPage) {
            currentPage = 1;
        } else {
            currentPage = Math.max(1, Math.min(currentPage, totalPages()));
        }

        renderActiveFilters();
        renderQuestions();
    }

    private void renderQuestions() {
        questionListContainer.getChildren().clear();

        if (filteredQuestions == null || filteredQuestions.isEmpty()) {
            VBox emptyCard = new VBox(8.0);
            emptyCard.getStyleClass().add("question-card");

            Label emptyTitle = new Label("No questions found");
            emptyTitle.getStyleClass().add("question-card-title");

            Label emptyText = new Label("Try a different keyword or clear your search.");
            emptyText.getStyleClass().add("question-card-description");
            emptyText.setWrapText(true);

            emptyCard.getChildren().addAll(emptyTitle, emptyText);
            questionListContainer.getChildren().add(emptyCard);
            updatePaginationUi();
            feedbackLabel.setText("No matching questions.");
            return;
        }

        int fromIndex = Math.max(0, (currentPage - 1) * PAGE_SIZE);
        int toIndex = Math.min(filteredQuestions.size(), fromIndex + PAGE_SIZE);
        List<Question> pageItems = filteredQuestions.subList(fromIndex, toIndex);

        for (Question question : pageItems) {
            questionListContainer.getChildren().add(buildQuestionCard(question));
        }

        updatePaginationUi();
        feedbackLabel.setText("Showing " + (fromIndex + 1) + "-" + toIndex + " of "
                + filteredQuestions.size() + " questions.");
    }

    private VBox buildQuestionCard(Question question) {
        HBox row = new HBox(14.0);
        row.getStyleClass().addAll("question-card", "question-list-row");
        row.setAlignment(Pos.TOP_LEFT);

        VBox leftRail = new VBox(2.0);
        leftRail.getStyleClass().addAll("question-score-rail", getDifficultyRailStyleClass(question));
        leftRail.setAlignment(Pos.TOP_CENTER);
        Label scoreValue = new Label(String.valueOf(Math.max(0, question.getVoteScore())));
        scoreValue.getStyleClass().add("question-score-value");
        Label scoreCaret = new Label("▼");
        scoreCaret.getStyleClass().add("question-score-caret");
        leftRail.getChildren().addAll(scoreValue, scoreCaret);

        VBox mainColumn = new VBox(8.0);
        HBox.setHgrow(mainColumn, Priority.ALWAYS);

        Label titleLabel = new Label(question.getName());
        titleLabel.getStyleClass().add("question-card-title");
        titleLabel.setWrapText(true);

        Label descriptionLabel = new Label(shorten(question.getDescription(), 150));
        descriptionLabel.getStyleClass().add("question-card-description");
        descriptionLabel.setWrapText(true);

        FlowPane tagsPane = new FlowPane();
        tagsPane.setHgap(8.0);
        tagsPane.setVgap(8.0);
        if (question.getTags() != null && !question.getTags().isEmpty()) {
            int shown = Math.min(2, question.getTags().size());
            for (int i = 0; i < shown; i++) {
                Label tagLabel = new Label(question.getTags().get(i));
                tagLabel.getStyleClass().add("question-tag");
                tagsPane.getChildren().add(tagLabel);
            }
        }
        mainColumn.getChildren().addAll(titleLabel, descriptionLabel, tagsPane);

        VBox rightColumn = new VBox(8.0);
        rightColumn.setAlignment(Pos.TOP_RIGHT);
        rightColumn.setMinWidth(140.0);

        Label difficultyBadge = new Label(question.getDifficulty() != null
                ? capitalize(question.getDifficulty().toString())
                : "Unknown");
        difficultyBadge.getStyleClass().addAll("question-badge", getDifficultyStyleClass(question));

        int solutionCount = question.getSolutions() != null ? question.getSolutions().size() : 0;
        Label solutionsLabel = new Label(solutionCount + " solutions");
        solutionsLabel.getStyleClass().add("question-meta");

        Label courseLabel = new Label(safeText(question.getCourse()));
        courseLabel.getStyleClass().add("question-meta");

        Button viewButton = new Button("Open");
        viewButton.getStyleClass().add("questions-open-button");
        viewButton.setOnAction(event -> openQuestion(question));

        rightColumn.getChildren().addAll(difficultyBadge, solutionsLabel, courseLabel, viewButton);

        row.getChildren().addAll(leftRail, mainColumn, rightColumn);
        row.setOnMouseClicked(event -> openQuestion(question));
        return wrapRow(row);
    }

    private VBox wrapRow(HBox row) {
        VBox wrapper = new VBox(row);
        wrapper.getStyleClass().add("question-row-wrapper");
        return wrapper;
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

    private String getDifficultyRailStyleClass(Question question) {
        if (question.getDifficulty() == null) {
            return "question-rail-medium";
        }
        switch (question.getDifficulty()) {
            case EASY:
                return "question-rail-easy";
            case HARD:
                return "question-rail-hard";
            case MEDIUM:
            default:
                return "question-rail-medium";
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

    private String capitalize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String lower = text.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private int totalPages() {
        if (filteredQuestions == null || filteredQuestions.isEmpty()) {
            return 1;
        }
        return (int) Math.ceil(filteredQuestions.size() / (double) PAGE_SIZE);
    }

    private void jumpToVisiblePage(int indexOffset) {
        int totalPages = totalPages();
        int windowStart = Math.max(1, currentPage - 1);
        if (windowStart + 2 > totalPages) {
            windowStart = Math.max(1, totalPages - 2);
        }
        int targetPage = windowStart + indexOffset;
        if (targetPage >= 1 && targetPage <= totalPages) {
            currentPage = targetPage;
            renderQuestions();
        }
    }

    private void updatePaginationUi() {
        int totalPages = totalPages();
        int windowStart = Math.max(1, currentPage - 1);
        if (windowStart + 2 > totalPages) {
            windowStart = Math.max(1, totalPages - 2);
        }

        updatePageLabel(pageOneLabel, windowStart, totalPages);
        updatePageLabel(pageTwoLabel, windowStart + 1, totalPages);
        updatePageLabel(pageThreeLabel, windowStart + 2, totalPages);

        if (previousPageButton != null) {
            previousPageButton.setDisable(currentPage <= 1);
        }
        if (nextPageButton != null) {
            nextPageButton.setDisable(currentPage >= totalPages);
        }
    }

    private void updatePageLabel(Label label, int pageNumber, int totalPages) {
        if (label == null) return;
        if (pageNumber <= totalPages) {
            label.setText(String.valueOf(pageNumber));
            label.setVisible(true);
            label.setManaged(true);
            label.getStyleClass().setAll("questions-page-number");
            if (pageNumber == currentPage) {
                label.getStyleClass().add("questions-page-number-active");
            }
        } else {
            label.setVisible(false);
            label.setManaged(false);
        }
    }

    private void renderActiveFilters() {
        if (activeFiltersContainer == null) return;
        activeFiltersContainer.getChildren().clear();
        addFilterChip(topicFilterBox, ALL_TOPICS, "questions-chip questions-chip-teal");
        addFilterChip(courseFilterBox, ALL_COURSES, "questions-chip questions-chip-blue");
        addFilterChip(difficultyFilterBox, ALL_LEVELS, "questions-chip questions-chip-green");
        addFilterChip(typeFilterBox, ALL_TYPES, "questions-chip questions-chip-blue");
    }

    private void addFilterChip(ComboBox<String> box, String allLabel, String styleClasses) {
        if (box == null || box.getValue() == null || box.getValue().equals(allLabel)) {
            return;
        }
        Label chip = new Label(box.getValue() + " ×");
        for (String cls : styleClasses.split(" ")) {
            chip.getStyleClass().add(cls);
        }
        activeFiltersContainer.getChildren().add(chip);
    }

    private ArrayList<Topic> selectedTopic() {
        if (topicFilterBox == null || topicFilterBox.getValue() == null || ALL_TOPICS.equals(topicFilterBox.getValue())) {
            return null;
        }
        ArrayList<Topic> selected = new ArrayList<>();
        selected.add(Topic.valueOf(topicFilterBox.getValue().toUpperCase().replace(" ", "_")));
        return selected;
    }

    private Course selectedCourse() {
        if (courseFilterBox == null || courseFilterBox.getValue() == null || ALL_COURSES.equals(courseFilterBox.getValue())) {
            return null;
        }
        return Course.valueOf(courseFilterBox.getValue().toUpperCase().replace(" ", "_"));
    }

    private Difficulty selectedDifficulty() {
        if (difficultyFilterBox == null || difficultyFilterBox.getValue() == null || ALL_LEVELS.equals(difficultyFilterBox.getValue())) {
            return null;
        }
        return Difficulty.valueOf(difficultyFilterBox.getValue().toUpperCase().replace(" ", "_"));
    }

    private QuestionType selectedType() {
        if (typeFilterBox == null || typeFilterBox.getValue() == null || ALL_TYPES.equals(typeFilterBox.getValue())) {
            return null;
        }
        return QuestionType.valueOf(typeFilterBox.getValue().toUpperCase().replace(" ", "_"));
    }

    private String formatEnum(String value) {
        String[] parts = value.toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.isEmpty()) continue;
            builder.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1));
            if (i < parts.length - 1) {
                builder.append(" ");
            }
        }
        return builder.toString();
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