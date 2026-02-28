package com.interview_prep_mm.model;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * Contributor
 * @author Will West
 */
public class Contributor extends Player {

    private ArrayList<Question> createdQuestions;
    private String contributorStatus;
    private boolean isAdmin;

    public Contributor(UUID userId, String username, String passwordHash, String email,
                       LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
                       int currentStreak, int longestStreak, LocalDate lastActivityDate,
                       int questionsPerDay, int currentProgress, LocalDate goalDate,
                       HashMap<Question, Integer> attemptedQuestions, ArrayList<Solution> solutions,
                       ArrayList<Question> bookmarkedQuestions, ArrayList<Question> createdQuestions,
                       String contributorStatus, File resume, String degree, boolean isAdmin) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
              currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
              goalDate, attemptedQuestions, solutions, bookmarkedQuestions);
        this.createdQuestions = createdQuestions;
        this.contributorStatus = contributorStatus;
        this.isAdmin = isAdmin;
    }

    public Contributor(Player player, String contributorStatus, File resume, String degree) {
        super(player.getUserId(), player.getUsername(), player.getPasswordHash(), player.getEmail(),
              player.getDateOfBirth(), player.getAccountStatus(), player.getCreatedAt(),
              player.getCurrentStreak(), player.getLongestStreak(), player.getLastActivityDate(),
              player.getQuestionsPerDay(), player.getCurrentProgress(), player.getGoalDate(),
              player.getAttemptedQuestions(), player.getSolutions(), player.getBookmarkedQuestions());
        this.contributorStatus = contributorStatus;
        this.createdQuestions = new ArrayList<>();
        this.isAdmin = false;
    }

    public Question createQuestion(String name, String description, ArrayList<String> tags,
                                   ArrayList<String> hints, Difficulty difficulty, int goalTime,
                                   Course course, ArrayList<Topic> topics) { return null; }

    public boolean editQuestion(Question question, String name, String description,
                                ArrayList<String> tags, ArrayList<String> hints,
                                ArrayList<Topic> topics, Difficulty difficulty,
                                int goalTime, Course course) { return false; }

    public boolean deleteQuestion(Question question) { return false; }

    public Contributor promoteUser(File resume, File degree, Player player) { return null; }

    public Contributor demoteUser(Player player) { return null; }

    // Getters and Setters
    public ArrayList<Question> getCreatedQuestions() { return createdQuestions; }
    public void setCreatedQuestions(ArrayList<Question> createdQuestions) { this.createdQuestions = createdQuestions; }

    public String getContributorStatus() { return contributorStatus; }
    public void setContributorStatus(String contributorStatus) { this.contributorStatus = contributorStatus; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }
}
