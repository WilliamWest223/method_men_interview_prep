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
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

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
            HBox row = new HBox(10);
            row.getStyleClass().add("admin-user-row");
            row.setAlignment(Pos.CENTER_LEFT);

            Label avatar = new Label(initialsFor(user.getUsername()));
            avatar.getStyleClass().add("admin-avatar");

            VBox identityBox = new VBox(2);
            Label username = new Label(user.getUsername());
            username.getStyleClass().add("admin-row-username");
            Label email = new Label(user.getEmail());
            email.getStyleClass().add("admin-row-email");
            identityBox.getChildren().addAll(username, email);

            Label rolePill = new Label(getRoleLabel(user));
            rolePill.getStyleClass().addAll("admin-pill", roleClass(user));

            Label statusPill = new Label(statusLabelFor(user));
            statusPill.getStyleClass().addAll("admin-pill", statusClass(user));

            Button promoteDemoteButton = createActionButton(user instanceof Contributor ? "Demote" : "Promote");
            Button suspendButton = createActionButton("Suspend");
            Button banButton = createActionButton(user.getAccountStatus() == AccountStatus.BANNED ? "Unban" : "Ban");
            Button reactivateButton = createActionButton("Reactivate");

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
                boolean wasBanned = user.getAccountStatus() == AccountStatus.BANNED;
                boolean success = wasBanned
                        ? Facade.getInstance().reactivateUser(user)
                        : Facade.getInstance().banUser(user);
                if (success) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback((wasBanned ? "Unbanned " : "Banned ") + user.getUsername() + ".");
                } else {
                    setFeedback("Unable to update status for " + user.getUsername() + ".");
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

            HBox actions = new HBox(6, promoteDemoteButton, suspendButton, banButton, reactivateButton);
            actions.setAlignment(Pos.CENTER_RIGHT);
            actions.getStyleClass().add("admin-actions-row");

            row.getChildren().addAll(avatar, identityBox, rolePill, statusPill, spacer, actions);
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
            row.getStyleClass().add("admin-rail-item");

            VBox reportBody = new VBox(4);
            Label reportType = new Label(report.content.toLowerCase().contains("comment") ? "Comment" : "Question");
            reportType.getStyleClass().add("admin-rail-tag");
            Label content = new Label("\"" + report.content + "\"");
            content.getStyleClass().add("admin-rail-title");
            Label by = new Label("Reported by " + report.reportedBy);
            by.getStyleClass().add("admin-rail-sub");
            reportBody.getChildren().addAll(reportType, content, by);

            Button removeButton = createActionButton("Remove");
            Button dismissButton = createActionButton("Dismiss");
            Button viewButton = createActionButton("View");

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
            HBox actions = new HBox(6, removeButton, dismissButton, viewButton);
            row.getChildren().addAll(reportBody, spacer, actions);
            reportsContainer.getChildren().add(row);
        }
    }

    private void renderContributorApplications() {
        contributorAppsContainer.getChildren().clear();
        ArrayList<Player> candidates = new ArrayList<>();
        for (User user : userPool) {
            if (user instanceof Player player
                    && user.getAccountStatus() == AccountStatus.ACTIVE
                    && player.hasPendingContributorApplication()) {
                candidates.add(player);
            }
        }

        if (candidates.isEmpty()) {
            contributorAppsContainer.getChildren().add(new Label("No pending contributor applications."));
            return;
        }

        int limit = Math.min(candidates.size(), 4);
        for (int i = 0; i < limit; i++) {
            Player candidate = candidates.get(i);
            HBox row = new HBox(8);
            row.getStyleClass().add("admin-rail-item");

            VBox infoBox = new VBox(3);
            Label info = new Label(candidate.getUsername());
            info.getStyleClass().add("admin-rail-title");
            Label subInfo = new Label(candidate.getEmail());
            subInfo.getStyleClass().add("admin-rail-sub");
            infoBox.getChildren().addAll(info, subInfo);

            Button approveButton = createActionButton("Approve");
            Button denyButton = createActionButton("Deny");
            Button viewButton = createActionButton("View");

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

            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            HBox actions = new HBox(6, approveButton, denyButton, viewButton);
            row.getChildren().addAll(infoBox, spacer, actions);
            contributorAppsContainer.getChildren().add(row);
        }
    }

    private void showApplicationFile(Player candidate) {
        String path = candidate.getContributorApplicationFilePath();
        if (path == null || path.isBlank()) {
            setFeedback("No application file attached for " + candidate.getUsername() + ".");
            return;
        }
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Contributor Application File");
        alert.setHeaderText("Application file for " + candidate.getUsername());

        try {
            File file = new File(path);
            if (!file.exists()) {
                alert.setContentText("File not found at:\n" + path);
                alert.showAndWait();
                return;
            }

            Image image = new Image(file.toURI().toString(), true);
            if (image.isError()) {
                alert.setContentText("Unable to preview file.\nPath:\n" + path);
                alert.showAndWait();
                return;
            }

            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(540);
            imageView.setFitHeight(420);

            VBox content = new VBox(10);
            Label pathLabel = new Label(path);
            pathLabel.setWrapText(true);
            content.getChildren().addAll(imageView, pathLabel);

            alert.getDialogPane().setContent(content);
            alert.showAndWait();
        } catch (Exception e) {
            alert.setContentText("Unable to preview file.\nPath:\n" + path);
            alert.showAndWait();
        }
    }

    private Button createActionButton(String label) {
        Button button = new Button(label);
        button.getStyleClass().add("admin-action-button");
        String lower = label.toLowerCase();
        if (lower.contains("approve") || lower.contains("promote") || lower.contains("reactivate")
                || lower.contains("unban")) {
            button.getStyleClass().add("admin-action-positive");
        } else if (lower.contains("suspend") || lower.contains("ban") || lower.contains("deny")
                || lower.contains("remove") || lower.contains("demote")) {
            button.getStyleClass().add("admin-action-negative");
        } else {
            button.getStyleClass().add("admin-action-neutral");
        }
        return button;
    }

    private String roleClass(User user) {
        if (user.isAdmin()) {
            return "admin-pill-admin";
        }
        if (user instanceof Contributor) {
            return "admin-pill-contributor";
        }
        return "admin-pill-player";
    }

    private String statusClass(User user) {
        if (user.getAccountStatus() == AccountStatus.BANNED) {
            return "admin-status-banned";
        }
        if (user.getAccountStatus() == AccountStatus.SUSPENDED) {
            return "admin-status-suspended";
        }
        return "admin-status-active";
    }

    private String statusLabelFor(User user) {
        String value = user.getAccountStatus() != null ? user.getAccountStatus().toString() : "ACTIVE";
        String lower = value.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private String initialsFor(String value) {
        if (value == null || value.isBlank()) {
            return "?";
        }
        return String.valueOf(Character.toUpperCase(value.charAt(0)));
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
