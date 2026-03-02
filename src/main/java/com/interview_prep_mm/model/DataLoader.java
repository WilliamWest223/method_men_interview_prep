package com.interview_prep_mm.model;

import java.io.FileReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class DataLoader extends DataConstants {

    public static ArrayList<User> getUsers() {
        ArrayList<User> users = new ArrayList<User>();

        try {
            FileReader reader = new FileReader(USER_FILE_NAME);
            JSONArray usersJSON = (JSONArray) new JSONParser().parse(reader);

            for (int i = 0; i < usersJSON.size(); i++) {
                JSONObject userJSON = (JSONObject) usersJSON.get(i);

                UUID userId = UUID.fromString((String) userJSON.get(USER_ID));
                String username = (String) userJSON.get(USER_USERNAME);
                String passwordHash = (String) userJSON.get(USER_PASSWORD_HASH);
                String email = (String) userJSON.get(USER_EMAIL);
                LocalDate dateOfBirth = LocalDate.parse((String) userJSON.get(USER_DATE_OF_BIRTH));
                AccountStatus status = AccountStatus.valueOf((String) userJSON.get(USER_STATUS));
                LocalDate createdAt = LocalDate.parse((String) userJSON.get(USER_CREATED_AT));
                int currentStreak = ((Long) userJSON.get(USER_CURRENT_STREAK)).intValue();
                int longestStreak = ((Long) userJSON.get(USER_LONGEST_STREAK)).intValue();
                LocalDate lastActivityDate = LocalDate.parse((String) userJSON.get(USER_LAST_ACTIVITY_DATE));
                int questionsPerDay = ((Long) userJSON.get(USER_QUESTIONS_PER_DAY)).intValue();
                int currentProgress = ((Long) userJSON.get(USER_CURRENT_PROGRESS)).intValue();
                LocalDate goalDate = LocalDate.parse((String) userJSON.get(USER_GOAL_DATE));
                boolean isAdmin = (boolean) userJSON.get(USER_IS_ADMIN);

                users.add(new User(userId, username, passwordHash, email, dateOfBirth,
                        status, createdAt, currentStreak, longestStreak, lastActivityDate,
                        questionsPerDay, currentProgress, goalDate, isAdmin));
            }

            return users;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public static void main(String[] args) {
        ArrayList<User> users = DataLoader.getUsers();
        for (User user : users) {
            System.out.println(user);
        }
    }
}