package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

/**
 * User
 * @author Will West
 */
public abstract class User {

    private String userId;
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
    private boolean isAdmin;
    private HashMap<String, Integer> attemptedQuestions;
    private ArrayList<String> bookmarkedQuestions;
    private ArrayList<Solution> solutions;
    private AccountStatus accountStatus;

    public User(String userId, String username, String passwordHash, String email,
                LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
                int currentStreak, int longestStreak, LocalDate lastActivityDate,
                int questionsPerDay, int currentProgress, LocalDate goalDate,
                HashMap<String, Integer> attemptedQuestions, ArrayList<Solution> solutions,
                ArrayList<String> bookmarkedQuestions) {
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

    public User(String userId, String username, String passwordHash, String email,
        LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
        int currentStreak, int longestStreak, LocalDate lastActivityDate,
        int questionsPerDay, int currentProgress, LocalDate goalDate, boolean isAdmin) {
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
        this.isAdmin = isAdmin;
        this.attemptedQuestions = new HashMap<>();
        this.solutions = new ArrayList<>();
        this.bookmarkedQuestions = new ArrayList<>();
    }

    public User(String userId, String username, String passwordHash, String email,
        LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
        int currentStreak, int longestStreak, LocalDate lastActivityDate,
        int questionsPerDay, int currentProgress, LocalDate goalDate,
        boolean isAdmin, ArrayList<Solution> solutions) {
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
        this.isAdmin = isAdmin;
        this.solutions = solutions;
        this.attemptedQuestions = new HashMap<>();
        this.bookmarkedQuestions = new ArrayList<>();
    }

    public boolean verifyPassword(String password) {
        // TODO: Replace with BCrypt hashing
        return Objects.equals(passwordHash, String.valueOf(password.hashCode()));
    }

    public boolean deleteAccount() {
        this.accountStatus = AccountStatus.BANNED;
        if (bookmarkedQuestions != null) bookmarkedQuestions.clear();
        if (solutions != null) solutions.clear();
        if (attemptedQuestions != null) attemptedQuestions.clear();
        return true;
    }

    public int updateStreak() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        if (lastActivityDate == null) {
            currentStreak = 1;
        } else if (lastActivityDate.equals(yesterday)) {
            currentStreak++;
        } else if (lastActivityDate.equals(today)) {
            // Same day should usually be a no-op, but repair invalid zero streak data.
            if (currentStreak <= 0) {
                currentStreak = 1;
                if (currentStreak > longestStreak) {
                    longestStreak = currentStreak;
                }
            }
            return currentStreak;
        } else {
            // streak broken
            currentStreak = 1;
        }

        if (currentStreak > longestStreak) {
            longestStreak = currentStreak;
        }
        lastActivityDate = today;
        return currentStreak;
    }

    public int resetStreak() {
        currentStreak = 0;
        return currentStreak;
    }

    public void incrementGoalProgress() {
        currentProgress++;
    }

    public void resetGoalProgress() {
        currentProgress = 0;
    }

    public boolean isGoalMet() {
        return currentProgress >= questionsPerDay;
    }

    public void attemptQuestion(Question question) {
        if (attemptedQuestions == null) attemptedQuestions = new HashMap<>();
        String id = question.getQuestionId();
        if (attemptedQuestions.containsKey(id)) {
            attemptedQuestions.put(id, attemptedQuestions.get(id) + 1);
        } else {
            attemptedQuestions.put(id, 1);
        }
        incrementGoalProgress();
        updateStreak();
    }

    public void submitSolution(Question question, String content, String codeFile, String imagePath) {
        if (solutions == null) solutions = new ArrayList<>();
        Solution solution = new Solution(question, this, content, codeFile, imagePath, 0);
        solutions.add(solution);
        question.addSolution(solution);
    }

    public void addBookmark(Question question) {
        if (bookmarkedQuestions == null) bookmarkedQuestions = new ArrayList<>();
        if (!bookmarkedQuestions.contains(question.getQuestionId())) {
            bookmarkedQuestions.add(question.getQuestionId());
        }
    }

    public void removeBookmark(Question question) {
        if (bookmarkedQuestions != null) {
            bookmarkedQuestions.remove(question.getQuestionId());
        }
    }

    public boolean isMatched() {
        return this.userId != null && this.username != null;
    }

    @Override
    public String toString() {
        return "User{username='" + username + "', email='" + email + "', streak=" + currentStreak
                + ", status=" + accountStatus + ", isAdmin=" + isAdmin + "}";
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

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

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }

    public HashMap<String, Integer> getAttemptedQuestions() { return attemptedQuestions; }
    public void setAttemptedQuestions(HashMap<String, Integer> attemptedQuestions) { this.attemptedQuestions = attemptedQuestions; }

    public ArrayList<String> getBookmarkedQuestions() { return bookmarkedQuestions; }
    public void setBookmarkedQuestions(ArrayList<String> bookmarkedQuestions) { this.bookmarkedQuestions = bookmarkedQuestions; }

    public ArrayList<Solution> getSolutions() { return solutions; }
    public void setSolutions(ArrayList<Solution> solutions) { this.solutions = solutions; }

    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
}