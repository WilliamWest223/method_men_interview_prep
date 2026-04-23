package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * Player
 *
 * @author Will West
 */
public class Player extends User {
    private String contributorApplicationStatement;
    private String contributorApplicationFilePath;

    public Player(String userId, String username, String passwordHash, String email,
            LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
            int currentStreak, int longestStreak, LocalDate lastActivityDate,
            int questionsPerDay, int currentProgress, LocalDate goalDate,
            HashMap<String, Integer> attemptedQuestions, ArrayList<Solution> solutions,
            ArrayList<String> bookmarkedQuestions) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
                currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
                goalDate, attemptedQuestions, solutions, bookmarkedQuestions);
        this.contributorApplicationStatement = null;
        this.contributorApplicationFilePath = null;
    }

    public Player(String userId, String username, String passwordHash, String email,
            LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
            int currentStreak, int longestStreak, LocalDate lastActivityDate,
            int questionsPerDay, int currentProgress, LocalDate goalDate,
            boolean isAdmin, ArrayList<Solution> solutions) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
                currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
                goalDate, isAdmin, solutions);
        this.contributorApplicationStatement = null;
        this.contributorApplicationFilePath = null;
    }

    public Player(String username, String password, String email, LocalDate dateOfBirth) {
        super(UUID.randomUUID().toString(), username,
                String.valueOf(password.hashCode()), // TODO: Replace with BCrypt hashing
                email, dateOfBirth, AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, null, 0, 0, null,
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
        this.contributorApplicationStatement = null;
        this.contributorApplicationFilePath = null;
    }

    public String getContributorApplicationStatement() {
        return contributorApplicationStatement;
    }

    public void setContributorApplicationStatement(String contributorApplicationStatement) {
        this.contributorApplicationStatement = contributorApplicationStatement;
    }

    public String getContributorApplicationFilePath() {
        return contributorApplicationFilePath;
    }

    public void setContributorApplicationFilePath(String contributorApplicationFilePath) {
        this.contributorApplicationFilePath = contributorApplicationFilePath;
    }

    public boolean hasPendingContributorApplication() {
        return contributorApplicationStatement != null && !contributorApplicationStatement.isBlank()
                && contributorApplicationFilePath != null && !contributorApplicationFilePath.isBlank();
    }

    public void clearContributorApplication() {
        contributorApplicationStatement = null;
        contributorApplicationFilePath = null;
    }
}
