package com.interview_prep_mm.controllers;

import java.io.IOException;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.PasswordHasher;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ProfileSettingsController {

    private enum ActivityTab {
        BOOKMARKS,
        ATTEMPTED,
        MY_QUESTIONS
    }

    @FXML private Label navUsernameLabel;
    @FXML private TextField searchProfileField;
    @FXML private Button adminNavButton;
    @FXML private Button sidebarOverviewButton;
    @FXML private Button sidebarAccountButton;
    @FXML private Label avatarLabel;
    @FXML private Label usernameLabel;
    @FXML private Label accountTypeLabel;
    @FXML private Label memberSinceLabel;
    @FXML private Label currentStreakLabel;
    @FXML private Label longestStreakLabel;
    @FXML private Label questionsAttemptedLabel;
    @FXML private Label dailyProgressLabel;
    @FXML private TextField dailyGoalField;
    @FXML private ProgressBar dailyProgressBar;
    @FXML private TextField editUsernameField;
    @FXML private TextField editEmailField;
    @FXML private javafx.scene.control.PasswordField currentPasswordField;
    @FXML private javafx.scene.control.PasswordField newPasswordField;
    @FXML private Label goalDateLabel;
    @FXML private Label goalDateDetailLabel;
    @FXML private Label settingsFeedbackLabel;
    @FXML private Label accountStatusLabel;
    @FXML private Label bookmarksCountLabel;
    @FXML private Label solutionsCountLabel;
    @FXML private Label pageFeedbackLabel;
    @FXML private VBox bookmarksContainer;
    @FXML private Button becomeContributorButton;
    @FXML private Button tabBookmarksButton;
    @FXML private Button tabAttemptedButton;
    @FXML private Button tabMyQuestionsButton;
    @FXML private VBox bookmarksTabPanel;
    @FXML private VBox attemptedTabPanel;
    @FXML private VBox myQuestionsTabPanel;
    @FXML private VBox attemptedContainer;
    @FXML private VBox myQuestionsContainer;
    @FXML private HBox activityTabBar;

    @FXML
    public void initialize() {
        Facade.getInstance().initialize();
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) return;

        String username = currentUser.getUsername() != null ? currentUser.getUsername() : "User";

        if (navUsernameLabel != null) {
            navUsernameLabel.setText(username);
        }
        if (adminNavButton != null) {
            boolean isAdmin = currentUser.isAdmin();
            adminNavButton.setVisible(isAdmin);
            adminNavButton.setManaged(isAdmin);
        }

        // Avatar — first letter of username, uppercased
        if (avatarLabel != null) {
            avatarLabel.setText(username.isEmpty() ? "?" : String.valueOf(username.charAt(0)).toUpperCase());
        }

        if (usernameLabel != null) usernameLabel.setText(username);

        // Account type (sidebar: compact role line; classes + profile-sidebar-role for layout)
        if (accountTypeLabel != null) {
            if (currentUser.isAdmin()) {
                accountTypeLabel.setText("Admin");
                accountTypeLabel.getStyleClass().setAll("profile-badge-admin", "profile-sidebar-role");
            } else if (currentUser instanceof Contributor) {
                accountTypeLabel.setText("Contributor");
                accountTypeLabel.getStyleClass().setAll("profile-badge-contributor", "profile-sidebar-role");
            } else {
                accountTypeLabel.setText("Player");
                accountTypeLabel.getStyleClass().setAll("profile-badge-player", "profile-sidebar-role");
            }
        }

        if (memberSinceLabel != null) {
            String since = currentUser.getCreatedAt() != null ? currentUser.getCreatedAt().toString() : "N/A";
            memberSinceLabel.setText("Member since " + since);
        }

        // Stats
        if (currentStreakLabel != null) currentStreakLabel.setText(String.valueOf(currentUser.getCurrentStreak()));
        if (longestStreakLabel != null) longestStreakLabel.setText(String.valueOf(currentUser.getLongestStreak()));
        if (questionsAttemptedLabel != null) {
            int solved = currentUser.getSolutions() != null ? currentUser.getSolutions().size() : 0;
            questionsAttemptedLabel.setText(String.valueOf(solved));
        }
        updateDailyProgressUi(currentUser);

        // Daily goal field
        if (dailyGoalField != null) dailyGoalField.setText(String.valueOf(currentUser.getQuestionsPerDay()));

        populateProfileFormFields(currentUser);

        String goalDateStr = currentUser.getGoalDate() != null ? currentUser.getGoalDate().toString() : "Not set";
        if (goalDateLabel != null) goalDateLabel.setText(goalDateStr);
        if (goalDateDetailLabel != null) goalDateDetailLabel.setText(goalDateStr.equals("Not set") ? "—" : goalDateStr);

        // Account details
        if (accountStatusLabel != null) {
            String status = currentUser.getAccountStatus() != null ? currentUser.getAccountStatus().toString() : "ACTIVE";
            accountStatusLabel.setText(status);
        }
        if (bookmarksCountLabel != null) {
            int bmCount = currentUser.getBookmarkedQuestions() != null ? currentUser.getBookmarkedQuestions().size() : 0;
            bookmarksCountLabel.setText(String.valueOf(bmCount));
        }
        if (solutionsCountLabel != null) {
            int solCount = currentUser.getSolutions() != null ? currentUser.getSolutions().size() : 0;
            solutionsCountLabel.setText(String.valueOf(solCount));
        }

        configureRoleSpecificProfileUi(currentUser);
        selectSidebarOverview();
        loadBookmarks();
        loadAttemptedQuestions(currentUser);
        loadMyQuestions(currentUser);
        selectActivityTab(ActivityTab.BOOKMARKS);
    }

    private void configureRoleSpecificProfileUi(User currentUser) {
        boolean plainPlayer = currentUser instanceof Player && !currentUser.isAdmin();
        boolean canSeeMyQuestions = currentUser instanceof Contributor || currentUser.isAdmin();

        if (becomeContributorButton != null) {
            becomeContributorButton.setVisible(plainPlayer);
            becomeContributorButton.setManaged(plainPlayer);
        }
        if (tabMyQuestionsButton != null) {
            tabMyQuestionsButton.setVisible(canSeeMyQuestions);
            tabMyQuestionsButton.setManaged(canSeeMyQuestions);
        }
    }

    private void populateProfileFormFields(User currentUser) {
        if (editUsernameField != null) {
            editUsernameField.setText(currentUser.getUsername() != null ? currentUser.getUsername() : "");
        }
        if (editEmailField != null) {
            editEmailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        }
        if (currentPasswordField != null) {
            currentPasswordField.clear();
        }
        if (newPasswordField != null) {
            newPasswordField.clear();
        }
    }

    private void updateDailyProgressUi(User currentUser) {
        int goal = Math.max(1, currentUser.getQuestionsPerDay());
        int prog = currentUser.getCurrentProgress();
        if (dailyProgressLabel != null) {
            dailyProgressLabel.setText(prog + " / " + goal);
        }
        if (dailyProgressBar != null) {
            dailyProgressBar.setProgress(Math.min(1.0, prog / (double) goal));
        }
    }

    private void selectSidebarOverview() {
        setSidebarNavActive(true);
    }

    private void setSidebarNavActive(boolean overviewActive) {
        if (sidebarOverviewButton != null) {
            if (overviewActive) {
                sidebarOverviewButton.getStyleClass().setAll("profile-sidebar-item", "profile-sidebar-item-active");
            } else {
                sidebarOverviewButton.getStyleClass().setAll("profile-sidebar-item");
            }
        }
        if (sidebarAccountButton != null) {
            if (overviewActive) {
                sidebarAccountButton.getStyleClass().setAll("profile-sidebar-item");
            } else {
                sidebarAccountButton.getStyleClass().setAll("profile-sidebar-item", "profile-sidebar-item-active");
            }
        }
    }

    @FXML
    private void handleSidebarOverview() {
        setFeedback("");
        setSidebarNavActive(true);
    }

    @FXML
    private void handleSidebarAccount() throws IOException {
        setFeedback("");
        App.setRoot("account-settings");
    }

    @FXML
    private void handleSearchQuestions() throws IOException {
        String keyword = searchProfileField != null ? searchProfileField.getText().trim() : "";
        if (keyword.isEmpty()) {
            setFeedback("Enter a keyword to search questions.");
            return;
        }
        Facade.getInstance().setPendingQuestionSearchKeyword(keyword);
        App.setRoot("questions");
    }

    @FXML
    private void handleSaveChanges() {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }

        String newUsername = editUsernameField != null ? editUsernameField.getText().trim() : "";
        String newEmail = editEmailField != null ? editEmailField.getText().trim() : "";
        if (newUsername.isEmpty() || newEmail.isEmpty()) {
            setFeedback("Username and email cannot be empty.");
            return;
        }

        String pwdCurrent = currentPasswordField != null ? currentPasswordField.getText() : "";
        String pwdNew = newPasswordField != null ? newPasswordField.getText() : "";
        boolean cur = !pwdCurrent.isEmpty();
        boolean neu = !pwdNew.isEmpty();
        if (cur != neu) {
            setFeedback("To change password, fill both current and new password, or leave both empty.");
            return;
        }
        String newPasswordHash = null;
        if (cur && neu) {
            if (!currentUser.verifyPassword(pwdCurrent)) {
                setFeedback("Current password is incorrect.");
                return;
            }
            newPasswordHash = PasswordHasher.hash(pwdNew);
        }

        String goalText = dailyGoalField != null ? dailyGoalField.getText().trim() : "";
        try {
            int goal = Integer.parseInt(goalText);
            if (goal < 1 || goal > 50) {
                setFeedback("Goal must be between 1 and 50 questions.");
                return;
            }
            currentUser.setQuestionsPerDay(goal);
        } catch (NumberFormatException e) {
            setFeedback("Please enter a valid whole number for questions per day.");
            return;
        }

        if (newPasswordHash != null) {
            currentUser.setPasswordHash(newPasswordHash);
        }
        currentUser.setUsername(newUsername);
        currentUser.setEmail(newEmail);
        Facade.getInstance().saveAll();

        if (usernameLabel != null) {
            usernameLabel.setText(newUsername);
        }
        if (navUsernameLabel != null) {
            navUsernameLabel.setText(newUsername);
        }
        if (avatarLabel != null) {
            avatarLabel.setText(newUsername.isEmpty() ? "?" : String.valueOf(newUsername.charAt(0)).toUpperCase());
        }
        updateDailyProgressUi(currentUser);
        setFeedback("Changes saved.");
    }

    @FXML
    private void handleCancelProfile() {
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        populateProfileFormFields(currentUser);
        if (dailyGoalField != null) {
            dailyGoalField.setText(String.valueOf(currentUser.getQuestionsPerDay()));
        }
        String goalDateStr = currentUser.getGoalDate() != null ? currentUser.getGoalDate().toString() : "Not set";
        if (goalDateLabel != null) {
            goalDateLabel.setText(goalDateStr);
        }
        if (goalDateDetailLabel != null) {
            goalDateDetailLabel.setText(goalDateStr.equals("Not set") ? "—" : goalDateStr);
        }
        updateDailyProgressUi(currentUser);
        setFeedback("");
    }

    @FXML
    private void handleDeleteAccount() throws IOException {
        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Delete Account");
        confirm.setHeaderText("Are you sure you want to delete your account?");
        confirm.setContentText("This action cannot be undone. All your data will be removed.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUser.deleteAccount();
            Facade.getInstance().saveAll();
        }
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    @FXML
    private void handleBecomeContributor() throws IOException {
        App.setRoot("contributor-application");
    }

    @FXML
    private void showBookmarksTab() {
        selectActivityTab(ActivityTab.BOOKMARKS);
    }

    @FXML
    private void showAttemptedTab() {
        selectActivityTab(ActivityTab.ATTEMPTED);
    }

    @FXML
    private void showMyQuestionsTab() {
        selectActivityTab(ActivityTab.MY_QUESTIONS);
    }

    private void selectActivityTab(ActivityTab tab) {
        if (tabBookmarksButton != null) {
            tabBookmarksButton.getStyleClass().setAll("profile-tab-button");
            if (tab == ActivityTab.BOOKMARKS) {
                tabBookmarksButton.getStyleClass().add("profile-tab-button-active");
            }
        }
        if (tabAttemptedButton != null) {
            tabAttemptedButton.getStyleClass().setAll("profile-tab-button");
            if (tab == ActivityTab.ATTEMPTED) {
                tabAttemptedButton.getStyleClass().add("profile-tab-button-active");
            }
        }
        if (tabMyQuestionsButton != null) {
            tabMyQuestionsButton.getStyleClass().setAll("profile-tab-button");
            if (tab == ActivityTab.MY_QUESTIONS) {
                tabMyQuestionsButton.getStyleClass().add("profile-tab-button-active");
            }
        }

        if (bookmarksTabPanel != null) {
            boolean on = tab == ActivityTab.BOOKMARKS;
            bookmarksTabPanel.setVisible(on);
            bookmarksTabPanel.setManaged(on);
        }
        if (attemptedTabPanel != null) {
            boolean on = tab == ActivityTab.ATTEMPTED;
            attemptedTabPanel.setVisible(on);
            attemptedTabPanel.setManaged(on);
        }
        if (myQuestionsTabPanel != null) {
            boolean on = tab == ActivityTab.MY_QUESTIONS;
            myQuestionsTabPanel.setVisible(on);
            myQuestionsTabPanel.setManaged(on);
        }
    }

    private void loadBookmarks() {
        if (bookmarksContainer == null) return;
        bookmarksContainer.getChildren().clear();

        ArrayList<Question> bookmarks = Facade.getInstance().getBookmarkedQuestions();
        if (bookmarks == null || bookmarks.isEmpty()) {
            Label noBookmarks = new Label("No bookmarked questions yet.");
            noBookmarks.getStyleClass().add("dashboard-table-row");
            bookmarksContainer.getChildren().add(noBookmarks);
            return;
        }

        for (Question q : bookmarks) {
            bookmarksContainer.getChildren().add(buildQuestionSummaryCard(q));
        }
    }

    private void loadAttemptedQuestions(User currentUser) {
        if (attemptedContainer == null) {
            return;
        }
        attemptedContainer.getChildren().clear();

        if (currentUser.getAttemptedQuestions() == null || currentUser.getAttemptedQuestions().isEmpty()) {
            Label empty = new Label("No attempted questions yet.");
            empty.getStyleClass().add("dashboard-table-row");
            attemptedContainer.getChildren().add(empty);
            return;
        }

        ArrayList<Question> rows = new ArrayList<>();
        for (Map.Entry<String, Integer> e : currentUser.getAttemptedQuestions().entrySet()) {
            Question q = Facade.getInstance().getAllQuestions().stream()
                    .filter(x -> x.getQuestionId().equals(e.getKey()))
                    .findFirst()
                    .orElse(null);
            if (q != null) {
                rows.add(q);
            }
        }
        rows.sort(Comparator.comparing(Question::getName, String.CASE_INSENSITIVE_ORDER));

        for (Question q : rows) {
            attemptedContainer.getChildren().add(buildQuestionSummaryCard(q));
        }
    }

    private void loadMyQuestions(User currentUser) {
        if (myQuestionsContainer == null) {
            return;
        }
        myQuestionsContainer.getChildren().clear();

        ArrayList<Question> created = Facade.getInstance().getQuestionsCreatedByUser(currentUser);
        if (created.isEmpty()) {
            Label empty = new Label("You have not created any questions yet.");
            empty.getStyleClass().add("dashboard-table-row");
            myQuestionsContainer.getChildren().add(empty);
            return;
        }

        for (Question q : created) {
            myQuestionsContainer.getChildren().add(buildQuestionSummaryCard(q));
        }
    }

    private VBox buildQuestionSummaryCard(Question q) {
        VBox card = new VBox(6);
        card.getStyleClass().addAll("dashboard-card", "profile-question-list-row");

        Label title = new Label(q.getName());
        title.getStyleClass().add("profile-question-row-title");

        Label meta = new Label(q.getDifficulty() + " | " + q.getQuestionType() + " | " + q.getCourse());
        meta.getStyleClass().add("profile-question-row-meta");

        Button goBtn = new Button("View Question");
        goBtn.getStyleClass().add("dashboard-secondary-button");
        goBtn.setOnAction(e -> {
            Facade.getInstance().setSelectedQuestion(q);
            try {
                App.setRoot("question-detail");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        card.getChildren().addAll(title, meta, goBtn);
        return card;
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
    private void handleQuestionsNav() throws IOException {
        App.setRoot("questions");
    }

    @FXML
    private void handleProfileNav() {
        // Already on profile — no-op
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
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    private void setFeedback(String msg) {
        if (settingsFeedbackLabel != null) settingsFeedbackLabel.setText(msg);
    }
}
