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

    public Player(UUID userId, String username, String passwordHash, String email,
                  LocalDate dateOfBirth, AccountStatus status, LocalDate createdAt,
                  int currentStreak, int longestStreak, LocalDate lastActivityDate,
                  int questionsPerDay, int currentProgress, LocalDate goalDate,
                  HashMap<Question, Integer> attemptedQuestions, ArrayList<Solution> solutions,
                  ArrayList<Question> bookmarkedQuestions) {
        super(userId, username, passwordHash, email, dateOfBirth, status, createdAt,
              currentStreak, longestStreak, lastActivityDate, questionsPerDay, currentProgress,
              goalDate, attemptedQuestions, solutions, bookmarkedQuestions);
    }

    public Player(String username, String password, String email, LocalDate dateOfBirth) {
        super(UUID.randomUUID(), username, password, email, dateOfBirth, null,
              LocalDate.now(), 0, 0, LocalDate.now(), 0, 0, null, null, null);
    }
}
