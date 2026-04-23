package com.interview_prep_mm.controllers;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.interview_prep_mm.App;
import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.User;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

public class AdminPanelController {

    @FXML private Label navUsernameLabel;
    @FXML private Label totalUsersLabel;
    @FXML private Label pendingReportsLabel;
    @FXML private Label contributorAppsLabel;
    @FXML private Label totalQuestionsLabel;
    @FXML private TextField userSearchField;
    @FXML private VBox userListContainer;
    @FXML private VBox reportsContainer;
    @FXML private VBox contributorAppsContainer;
    @FXML private Label actionFeedbackLabel;

    private List<User> userPool = new ArrayList<>();
    private final List<ReportItem> reportItems = new ArrayList<>();

    @FXML
    public void initialize() throws IOException {
        Facade.getInstance().initialize();

        User currentUser = Facade.getInstance().getCurrentUser();
        if (currentUser == null || !currentUser.isAdmin()) {
            App.setRoot("dashboard");
            return;
        }

        navUsernameLabel.setText(currentUser.getUsername());
        seedReports();
        refreshAllData();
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
    private void handleAdminNav() {
        setFeedback("You are already on Admin.");
    }

    @FXML
    private void handleSearchUsers() {
        String keyword = userSearchField.getText() == null ? "" : userSearchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            renderUsers(userPool);
            setFeedback("Showing all users.");
            return;
        }

        ArrayList<User> filtered = new ArrayList<>();
        for (User user : userPool) {
            String username = user.getUsername() == null ? "" : user.getUsername().toLowerCase();
            String email = user.getEmail() == null ? "" : user.getEmail().toLowerCase();
            if (username.contains(keyword) || email.contains(keyword)) {
                filtered.add(user);
            }
        }
        renderUsers(filtered);
        setFeedback("Found " + filtered.size() + " matching user(s).");
    }

    @FXML
    private void handleRefreshData() {
        refreshAllData();
        setFeedback("Admin data refreshed.");
    }

    @FXML
    private void handleLogout() throws IOException {
        Facade.getInstance().logout();
        App.setRoot("home");
    }

    private void refreshAllData() {
        userPool = Facade.getInstance().getAllUsers();
        updateHeaderStats();
        renderUsers(userPool);
        renderReports();
        renderContributorApplications();
    }

    private void updateHeaderStats() {
        ArrayList<Question> allQuestions = Facade.getInstance().getAllQuestions();
        int totalUsers = userPool != null ? userPool.size() : 0;
        int contributorApps = countContributorCandidates();

        totalUsersLabel.setText(String.valueOf(totalUsers));
        pendingReportsLabel.setText(String.valueOf(reportItems.size()));
        contributorAppsLabel.setText(String.valueOf(contributorApps));
        totalQuestionsLabel.setText(String.valueOf(allQuestions.size()));
    }

    private int countContributorCandidates() {
        if (userPool == null) {
            return 0;
        }

        int count = 0;
        for (User user : userPool) {
            if (user instanceof Player player
                    && !user.isAdmin()
                    && user.getAccountStatus() == AccountStatus.ACTIVE
                    && player.hasPendingContributorApplication()) {
                count++;
            }
        }
        return count;
    }

    private void renderUsers(List<User> users) {
        userListContainer.getChildren().clear();

        if (users == null || users.isEmpty()) {
            userListContainer.getChildren().add(new Label("No users found."));
            return;
        }

        User currentUser = Facade.getInstance().getCurrentUser();
        int limit = Math.min(users.size(), 8);
        for (int i = 0; i < limit; i++) {
            User user = users.get(i);
            HBox row = new HBox(8);

            Label info = new Label(user.getUsername() + " (" + user.getEmail() + ") | "
                    + getRoleLabel(user) + " | " + user.getAccountStatus());
            Button promoteDemoteButton = new Button(user instanceof Contributor ? "Demote" : "Promote");
            Button suspendButton = new Button("Suspend");
            Button banButton = new Button("Ban");
            Button reactivateButton = new Button("Reactivate");

            boolean isSelf = currentUser != null && currentUser.getUserId().equals(user.getUserId());
            if (isSelf) {
                promoteDemoteButton.setDisable(true);
                suspendButton.setDisable(true);
                banButton.setDisable(true);
            }

            promoteDemoteButton.setOnAction(event -> handlePromoteDemote(user));
            suspendButton.setOnAction(event -> {
                if (Facade.getInstance().suspendUser(user)) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback("Suspended " + user.getUsername() + ".");
                } else {
                    setFeedback("Unable to suspend " + user.getUsername() + ".");
                }
            });
            banButton.setOnAction(event -> {
                if (Facade.getInstance().banUser(user)) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback("Banned " + user.getUsername() + ".");
                } else {
                    setFeedback("Unable to ban " + user.getUsername() + ".");
                }
            });
            reactivateButton.setOnAction(event -> {
                if (Facade.getInstance().reactivateUser(user)) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback("Reactivated " + user.getUsername() + ".");
                } else {
                    setFeedback("Unable to reactivate " + user.getUsername() + ".");
                }
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            row.getChildren().addAll(info, spacer, promoteDemoteButton, suspendButton, banButton, reactivateButton);
            userListContainer.getChildren().add(row);
        }
    }

    private void handlePromoteDemote(User user) {
        if (user instanceof Player player) {
            boolean promoted = Facade.getInstance().promoteUser(player, new File("pending_resume.pdf"), "Computer Science");
            if (promoted) {
                Facade.getInstance().saveAll();
                refreshAllData();
                setFeedback("Promoted " + user.getUsername() + " to contributor.");
            } else {
                setFeedback("Unable to promote " + user.getUsername() + ".");
            }
            return;
        }

        if (user instanceof Contributor contributor) {
            boolean demoted = Facade.getInstance().demoteUser(contributor);
            if (demoted) {
                Facade.getInstance().saveAll();
                refreshAllData();
                setFeedback("Demoted " + user.getUsername() + " to player.");
            } else {
                setFeedback("Unable to demote " + user.getUsername() + ".");
            }
            return;
        }

        setFeedback("Unsupported user type for this action.");
    }

    private void renderReports() {
        reportsContainer.getChildren().clear();
        if (reportItems.isEmpty()) {
            reportsContainer.getChildren().add(new Label("No pending reports."));
            return;
        }

        for (ReportItem report : reportItems) {
            HBox row = new HBox(8);
            Label content = new Label(report.content + " (reported by " + report.reportedBy + ")");
            Button removeButton = new Button("Remove");
            Button dismissButton = new Button("Dismiss");
            Button viewButton = new Button("View");

            removeButton.setOnAction(event -> {
                reportItems.remove(report);
                refreshAllData();
                setFeedback("Removed reported content: " + report.content);
            });
            dismissButton.setOnAction(event -> {
                reportItems.remove(report);
                refreshAllData();
                setFeedback("Dismissed report: " + report.content);
            });
            viewButton.setOnAction(event -> setFeedback("Viewing report: " + report.content + "."));

            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            row.getChildren().addAll(content, spacer, removeButton, dismissButton, viewButton);
            reportsContainer.getChildren().add(row);
        }
    }

    private void renderContributorApplications() {
        contributorAppsContainer.getChildren().clear();
        ArrayList<User> candidates = new ArrayList<>();
        for (User user : userPool) {
            if (user instanceof Player player
                    && user.getAccountStatus() == AccountStatus.ACTIVE
                    && player.hasPendingContributorApplication()) {
                candidates.add(user);
            }
        }

        if (candidates.isEmpty()) {
            contributorAppsContainer.getChildren().add(new Label("No pending contributor applications."));
            return;
        }

        int limit = Math.min(candidates.size(), 4);
        for (int i = 0; i < limit; i++) {
            Player candidate = (Player) candidates.get(i);
            VBox row = new VBox(10);
            row.getStyleClass().add("admin-contributor-app-row");
            String statement = candidate.getContributorApplicationStatement();
            String filePath = candidate.getContributorApplicationFilePath();
            String trimmedStatement = statement == null ? "" : statement.trim();
            String preview = trimmedStatement.length() > 120
                    ? trimmedStatement.substring(0, 120) + "..."
                    : trimmedStatement;
            String filePreview = toFilePreview(filePath);

            VBox details = new VBox(4);

            Label identityLabel = new Label(candidate.getUsername() + " (" + candidate.getEmail() + ")");
            identityLabel.getStyleClass().add("admin-contributor-app-title");

            Label statementLabel = new Label("Statement: " + preview);
            statementLabel.setWrapText(true);
            statementLabel.getStyleClass().add("admin-contributor-app-text");

            Label fileLabel = new Label("File: " + filePreview);
            fileLabel.setWrapText(true);
            fileLabel.getStyleClass().add("admin-contributor-app-file");
            if (filePath != null && !filePath.isBlank()) {
                fileLabel.setTooltip(new Tooltip(filePath));
            }

            details.getChildren().addAll(identityLabel, statementLabel, fileLabel);

            HBox actions = new HBox(8);
            actions.setAlignment(Pos.CENTER_RIGHT);
            Button viewButton = new Button("View File");
            Button approveButton = new Button("Approve");
            Button denyButton = new Button("Deny");
            viewButton.getStyleClass().add("dashboard-secondary-button");
            approveButton.getStyleClass().add("dashboard-secondary-button");
            denyButton.getStyleClass().add("dashboard-secondary-button");
            viewButton.getStyleClass().add("admin-contributor-action");
            approveButton.getStyleClass().add("admin-contributor-action");
            denyButton.getStyleClass().add("admin-contributor-action");

            approveButton.setOnAction(event -> {
                boolean promoted = Facade.getInstance().promoteUser(
                        candidate,
                        new File(candidate.getContributorApplicationFilePath()),
                        "Application review approved by admin");
                if (promoted) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback("Approved contributor application for " + candidate.getUsername() + ".");
                } else {
                    setFeedback("Unable to approve " + candidate.getUsername() + ".");
                }
            });

            denyButton.setOnAction(event -> {
                candidate.clearContributorApplication();
                Facade.getInstance().saveAll();
                refreshAllData();
                setFeedback("Denied contributor application for " + candidate.getUsername() + ".");
            });
            viewButton.setOnAction(event -> showApplicationFile(candidate));

            actions.getChildren().addAll(viewButton, approveButton, denyButton);
            row.getChildren().addAll(details, actions);
            contributorAppsContainer.getChildren().add(row);
        }
    }

    private String toFilePreview(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return "No file provided";
        }
        try {
            File file = new File(filePath);
            String name = file.getName();
            if (name == null || name.isBlank()) {
                return filePath;
            }
            return name;
        } catch (Exception e) {
            return filePath;
        }
    }

    private void showApplicationFile(Player candidate) {
        if (candidate == null || candidate.getContributorApplicationFilePath() == null
                || candidate.getContributorApplicationFilePath().isBlank()) {
            setFeedback("No file attached for this application.");
            return;
        }

        File file = new File(candidate.getContributorApplicationFilePath());
        if (!file.exists() || file.isDirectory()) {
            setFeedback("Submitted file no longer exists on disk.");
            return;
        }

        String fileName = file.getName().toLowerCase();
        if (fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")
                || fileName.endsWith(".gif") || fileName.endsWith(".webp")) {
            Alert imageAlert = new Alert(AlertType.INFORMATION);
            imageAlert.setTitle("Application File Preview");
            imageAlert.setHeaderText(candidate.getUsername() + " - " + file.getName());

            ImageView imageView = new ImageView(new Image(file.toURI().toString(), true));
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(520);
            imageView.setFitHeight(360);
            imageAlert.getDialogPane().setContent(imageView);
            imageAlert.showAndWait();
            return;
        }

        Alert fileAlert = new Alert(AlertType.INFORMATION);
        fileAlert.setTitle("Application File Details");
        fileAlert.setHeaderText(candidate.getUsername() + " - " + file.getName());
        TextArea fileDetails = new TextArea(file.getAbsolutePath());
        fileDetails.setEditable(false);
        fileDetails.setWrapText(true);
        fileDetails.setPrefRowCount(4);
        fileAlert.getDialogPane().setContent(fileDetails);
        fileAlert.showAndWait();
    }

    private String getRoleLabel(User user) {
        if (user.isAdmin()) {
            return "Admin";
        }
        if (user instanceof Contributor) {
            return "Contributor";
        }
        return "Player";
    }

    private void seedReports() {
        // intentionally left empty — real report data will be loaded from Facade once reporting is implemented
    }

    private void setFeedback(String message) {
        if (actionFeedbackLabel != null) {
            actionFeedbackLabel.setText(message);
        }
    }

    private static class ReportItem {
        private final String content;
        private final String reportedBy;

        private ReportItem(String content, String reportedBy) {
            this.content = content;
            this.reportedBy = reportedBy;
        }
    }
}
