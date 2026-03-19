package com.interview_prep_mm.model;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Contributor
 *
 * @author Will West
 */
public class Contributor extends User {

    private ArrayList<String> createdQuestions;
    private String contributorStatus;
    private File resume;
    private String degree;

    public Contributor(String userId, String username, String passwordHash, String email,
            LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
            int currentStreak, int longestStreak, LocalDate lastActivityDate,
            int questionsPerDay, int currentProgress, LocalDate goalDate,
            HashMap<String, Integer> attemptedQuestions, ArrayList<Solution> solutions,
            ArrayList<String> bookmarkedQuestions, ArrayList<String> createdQuestions,
            String contributorStatus, File resume, String degree, boolean isAdmin) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
                currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
                goalDate, attemptedQuestions, solutions, bookmarkedQuestions);
        this.createdQuestions = createdQuestions;
        this.contributorStatus = contributorStatus;
        this.resume = resume;
        this.degree = degree;
        // isAdmin is set on User via the inherited setter
        this.setAdmin(isAdmin);
    }

    public Contributor(Player player, String contributorStatus, File resume, String degree) {
        super(player.getUserId(), player.getUsername(), player.getPasswordHash(), player.getEmail(),
                player.getDateOfBirth(), player.getAccountStatus(), player.getCreatedAt(),
                player.getCurrentStreak(), player.getLongestStreak(), player.getLastActivityDate(),
                player.getQuestionsPerDay(), player.getCurrentProgress(), player.getGoalDate(),
                player.getAttemptedQuestions(), player.getSolutions(), player.getBookmarkedQuestions());
        this.createdQuestions = new ArrayList<>();
        this.contributorStatus = contributorStatus;
        this.resume = resume;
        this.degree = degree;
        // New contributors are not admins by default
        this.setAdmin(false);
    }

    public Contributor(String userId, String username, String passwordHash, String email,
            LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
            int currentStreak, int longestStreak, LocalDate lastActivityDate,
            int questionsPerDay, int currentProgress, LocalDate goalDate,
            boolean isAdmin, ArrayList<Solution> solutions) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
                currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
                goalDate, isAdmin, solutions);
        this.createdQuestions = new ArrayList<>();
        this.contributorStatus = "PENDING";
        this.resume = null;
        this.degree = null;
        this.setAdmin(isAdmin);
    }

    public Question createQuestion(String name, String description, ArrayList<String> tags,
            ArrayList<String> hints, Difficulty difficulty, int goalTime,
            Course course, ArrayList<Topic> topics) {
        // NOTE: QuestionType defaults to FREE_RESPONSE; Facade overload handles specific types
        Question question = new Question(name, description, QuestionType.FREE_RESPONSE, tags,
                hints, difficulty, goalTime, course, topics, this);
        if (createdQuestions == null) {
            createdQuestions = new ArrayList<>();
        }
        createdQuestions.add(question.getQuestionId());
        return question;
    }

    public boolean editQuestion(Question question, String name, String description,
            ArrayList<String> tags, ArrayList<String> hints,
            ArrayList<Topic> topics, Difficulty difficulty,
            int goalTime, Course course) {
        if (!isAdmin() && (createdQuestions == null || !createdQuestions.contains(question.getQuestionId()))) {
            return false;
        }
        question.setName(name);
        question.setDescription(description);
        question.setTags(tags);
        question.setHints(hints);
        question.setTopics(topics);
        question.setDifficulty(difficulty);
        question.setGoalTime(goalTime);
        question.setCourse(course);
        return true;
    }

    public boolean deleteQuestion(Question question) {
        if (!isAdmin() && (createdQuestions == null || !createdQuestions.contains(question.getQuestionId()))) {
            return false;
        }
        if (createdQuestions != null) {
            createdQuestions.remove(question.getQuestionId());
        }
        return true;
    }

    public Contributor promoteUser(File resume, String degree, Player player) {
        if (!isAdmin()) {
            return null;
        }
        return new Contributor(player, "APPROVED", resume, degree);
    }

    public Contributor demoteUser(Player player) {
        if (!isAdmin()) {
            return null;
        }
        // Caller should replace the Contributor in UserList with a new Player object
        return null;
    }

    // Getters and Setters
    public ArrayList<String> getCreatedQuestions() {
        return createdQuestions;
    }

    public void setCreatedQuestions(ArrayList<String> createdQuestions) {
        this.createdQuestions = createdQuestions;
    }

    public String getContributorStatus() {
        return contributorStatus;
    }

    public void setContributorStatus(String contributorStatus) {
        this.contributorStatus = contributorStatus;
    }

    public File getResume() {
        return resume;
    }

    public void setResume(File resume) {
        this.resume = resume;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }
}
