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
            if (user instanceof Player && !user.isAdmin() && user.getAccountStatus() == AccountStatus.ACTIVE) {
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
            if (user instanceof Player && user.getAccountStatus() == AccountStatus.ACTIVE) {
                candidates.add(user);
            }
        }

        if (candidates.isEmpty()) {
            contributorAppsContainer.getChildren().add(new Label("No pending contributor applications."));
            return;
        }

        int limit = Math.min(candidates.size(), 4);
        for (int i = 0; i < limit; i++) {
            User candidate = candidates.get(i);
            HBox row = new HBox(8);
            Label info = new Label(candidate.getUsername() + " - " + candidate.getEmail());
            Button approveButton = new Button("Approve");
            Button denyButton = new Button("Deny");

            approveButton.setOnAction(event -> {
                boolean promoted = Facade.getInstance().promoteUser((Player) candidate, new File("pending_resume.pdf"),
                        "Computer Science");
                if (promoted) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback("Approved contributor application for " + candidate.getUsername() + ".");
                } else {
                    setFeedback("Unable to approve " + candidate.getUsername() + ".");
                }
            });

            denyButton.setOnAction(event -> {
                if (Facade.getInstance().suspendUser(candidate)) {
                    Facade.getInstance().saveAll();
                    refreshAllData();
                    setFeedback("Denied application and suspended " + candidate.getUsername() + ".");
                } else {
                    setFeedback("Unable to deny " + candidate.getUsername() + ".");
                }
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            row.getChildren().addAll(info, spacer, approveButton, denyButton);
            contributorAppsContainer.getChildren().add(row);
        }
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
        if (!reportItems.isEmpty()) {
            return;
        }
        reportItems.add(new ReportItem("Irrelevant meme question", "jhen"));
        reportItems.add(new ReportItem("Spam content in comment", "phoenix_t"));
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
