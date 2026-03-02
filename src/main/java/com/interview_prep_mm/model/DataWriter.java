package com.interview_prep_mm.model;

import java.io.FileWriter;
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

        return userJSON;
    }

    private static boolean writeToFile(String fileName, JSONArray data) {
        try (FileWriter file = new FileWriter(fileName)) {
            file.write(data.toJSONString());
            file.flush();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        ArrayList<User> users = DataLoader.getUsers();
        boolean success = DataWriter.saveUsers(users);
        if (success) {
            System.out.println("Users saved successfully to test file!");
        } else {
            System.out.println("Failed to save users.");
        }
    }
}