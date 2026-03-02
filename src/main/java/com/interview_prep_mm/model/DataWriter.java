package com.interview_prep_mm.model;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class DataWriter extends DataConstants {

    public static boolean saveUsers(ArrayList<User> users) {
        JSONArray usersJSON = new JSONArray();

        for (User user : users) {
            usersJSON.add(getUserJSON(user));
        }

        return writeToFile(USER_TEMP_FILE_NAME, usersJSON);
    }

    private static JSONObject getUserJSON(User user) {
        JSONObject userJSON = new JSONObject();

        // Basic user info
        userJSON.put(USER_ID, user.getUserId().toString());
        userJSON.put(USER_USERNAME, user.getUsername());
        userJSON.put(USER_PASSWORD_HASH, user.getPasswordHash());
        userJSON.put(USER_EMAIL, user.getEmail());
        userJSON.put(USER_DATE_OF_BIRTH, user.getDateOfBirth().toString());
        userJSON.put(USER_STATUS, user.getAccountStatus().toString());
        userJSON.put(USER_CREATED_AT, user.getCreatedAt().toString());
        userJSON.put(USER_CURRENT_STREAK, user.getCurrentStreak());
        userJSON.put(USER_LONGEST_STREAK, user.getLongestStreak());
        userJSON.put(USER_LAST_ACTIVITY_DATE, user.getLastActivityDate().toString());
        userJSON.put(USER_QUESTIONS_PER_DAY, user.getQuestionsPerDay());
        userJSON.put(USER_CURRENT_PROGRESS, user.getCurrentProgress());
        userJSON.put(USER_GOAL_DATE, user.getGoalDate().toString());
        //userJSON.put(USER_IS_ADMIN, user.isAdmin());

        // Solutions
        JSONArray solutionsJSON = new JSONArray();

        for (Solution solution : user.getSolutions()) {
            solutionsJSON.add(getSolutionJSON(solution));
        }

        userJSON.put(USER_SOLUTIONS, solutionsJSON);

        return userJSON;
    }

    private static JSONObject getSolutionJSON(Solution solution) {
        JSONObject solutionJSON = new JSONObject();

        solutionJSON.put(SOLUTION_ID, solution.getSolutionId().toString());
        solutionJSON.put(SOLUTION_CONTENT, solution.getContent());
        solutionJSON.put(SOLUTION_CODE_FILE, solution.getCodeFile());
        solutionJSON.put(SOLUTION_IMAGE_PATH, solution.getImagePath());
        solutionJSON.put(SOLUTION_SUBMITTED_AT, solution.getSubmittedAt().toString());
        solutionJSON.put(SOLUTION_TIME_SPENT, solution.getTimeSpent());
        solutionJSON.put(SOLUTION_UPVOTES, solution.getUpvotes());
        solutionJSON.put(SOLUTION_DOWNVOTES, solution.getDownvotes());

        // Author temp fix
        JSONObject authorJSON = new JSONObject();

        if (solution.getAuthor() != null) {
            authorJSON.put(USER_ID, solution.getAuthor().getUserId().toString());
            authorJSON.put(USER_USERNAME, solution.getAuthor().getUsername());
        } else {
            // Temporary fallback to prevent crash
            authorJSON.put(USER_ID, "unknown");
            authorJSON.put(USER_USERNAME, "unknown");
        }

        solutionJSON.put(SOLUTION_AUTHOR, authorJSON);

        // Comments (empty for now)
        solutionJSON.put(SOLUTION_COMMENTS, new JSONArray());

        return solutionJSON;
    }

    private static boolean writeToFile(String fileName, JSONArray data) {
        try (FileWriter file = new FileWriter(fileName)) {
            file.write(data.toJSONString());
            file.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        ArrayList<User> users = DataLoader.getUsers();
        boolean success = saveUsers(users);

        if (success) {
            System.out.println("Users saved successfully.");
        } else {
            System.out.println("Failed to save users.");
        }
    }
}