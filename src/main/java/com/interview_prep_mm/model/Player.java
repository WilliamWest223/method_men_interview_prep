package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * Player
 * @author Will West
 */
public class Player extends User {

    public Player(String userId, String username, String passwordHash, String email,
                  LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
                  int currentStreak, int longestStreak, LocalDate lastActivityDate,
                  int questionsPerDay, int currentProgress, LocalDate goalDate,
                  HashMap<Question, Integer> attemptedQuestions, ArrayList<Solution> solutions,
                  ArrayList<String> bookmarkedQuestionIds) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
              currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
              goalDate, attemptedQuestions, solutions, bookmarkedQuestionIds);
    }

    public Player(String username, String password, String email, LocalDate dateOfBirth) {
        super(UUID.randomUUID().toString(), username,
              String.valueOf(password.hashCode()), // TODO: Replace with BCrypt hashing
              email, dateOfBirth, AccountStatus.ACTIVE, LocalDate.now(),
              0, 0, null, 0, 0, null,
              new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }
}
