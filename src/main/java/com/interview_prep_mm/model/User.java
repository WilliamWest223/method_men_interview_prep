package com.interview_prep_mm.model;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * User
 * @author Will West
 */
public class User {

    private UUID userId;
    private String username;
    private String passwordHash;
    private String email;
    private LocalDate dateOfBirth;
    private LocalDate createdAt;
    private int currentStreak;
    private int longestStreak;
    private LocalDate lastActivityDate;
    private int questionsPerDay;
    private int currentProgress;
    private LocalDate goalDate;
    private HashMap<Question, Integer> attemptedQuestions;
    private ArrayList<Question> bookmarkedQuestions;
    private ArrayList<Solution> solutions;
    private AccountStatus accountStatus;

    public User(UUID userId, String username, String passwordHash, String email,
                LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
                int currentStreak, int longestStreak, LocalDate lastActivityDate,
                int questionsPerDay, int currentProgress, LocalDate goalDate,
                HashMap<Question, Integer> attemptedQuestions, ArrayList<Solution> solutions,
                ArrayList<Question> bookmarkedQuestions) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.accountStatus = status;
        this.createdAt = createdAt;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.lastActivityDate = lastActivityDate;
        this.questionsPerDay = questionsPerDay;
        this.currentProgress = currentProgress;
        this.goalDate = goalDate;
        this.attemptedQuestions = attemptedQuestions;
        this.solutions = solutions;
        this.bookmarkedQuestions = bookmarkedQuestions;
    }

    public boolean verifyPassword(String password) { return false; }
    public boolean deleteAccount() { return false; }
    public int updateStreak() { return 0; }
    public int resetStreak() { return 0; }
    public void incrementGoalProgress() {}
    public void resetGoalProgress() {}
    public boolean isGoalMet() { return false; }
    public void attemptQuestion(Question question) {}
    public void submitSolution(Question question, String content, String codeFile, String imagePath) {}
    public void addBookmark(Question question) {}
    public void removeBookmark(Question question) {}
    public boolean isMatched() { return false; }

    @Override
    public String toString() { return null; }

    // Getters and Setters
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getLongestStreak() { return longestStreak; }
    public void setLongestStreak(int longestStreak) { this.longestStreak = longestStreak; }

    public LocalDate getLastActivityDate() { return lastActivityDate; }
    public void setLastActivityDate(LocalDate lastActivityDate) { this.lastActivityDate = lastActivityDate; }

    public int getQuestionsPerDay() { return questionsPerDay; }
    public void setQuestionsPerDay(int questionsPerDay) { this.questionsPerDay = questionsPerDay; }

    public int getCurrentProgress() { return currentProgress; }
    public void setCurrentProgress(int currentProgress) { this.currentProgress = currentProgress; }

    public LocalDate getGoalDate() { return goalDate; }
    public void setGoalDate(LocalDate goalDate) { this.goalDate = goalDate; }

    public HashMap<Question, Integer> getAttemptedQuestions() { return attemptedQuestions; }
    public void setAttemptedQuestions(HashMap<Question, Integer> attemptedQuestions) { this.attemptedQuestions = attemptedQuestions; }

    public ArrayList<Question> getBookmarkedQuestions() { return bookmarkedQuestions; }
    public void setBookmarkedQuestions(ArrayList<Question> bookmarkedQuestions) { this.bookmarkedQuestions = bookmarkedQuestions; }

    public ArrayList<Solution> getSolutions() { return solutions; }
    public void setSolutions(ArrayList<Solution> solutions) { this.solutions = solutions; }

    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
}
