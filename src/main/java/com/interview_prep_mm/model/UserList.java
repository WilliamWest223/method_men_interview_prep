package com.interview_prep_mm.model;
import java.util.ArrayList;
/**
 * @author Phoenix Toon
 */
public class UserList {

    private static UserList instance;
    
    private ArrayList<User> users;

    private UserList() {
        users = DataLoader.getUsers();
    }

    public static UserList getInstance() {
        if (instance == null) {
            instance = new UserList();
        }
        return instance;
    }

    public void addUser(User user) {
        if (user != null && !users.contains(user)) {
            users.add(user);
        }
    }

    public void removeUser(User user) {
        users.remove(user);
    }

    public void updateUser(User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equals(user.getUserId())) {
                users.set(i, user);
                return;
            }
        }
    }

    public User findUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public User findUserByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }
        return null;
    }

    public ArrayList<User> searchUsers(String username, String email) {
        ArrayList<User> results = new ArrayList<>();
        for (User user : users) {
            if ((username != null && user.getUsername().contains(username)) ||
                (email != null && user.getEmail().contains(email))) {
                results.add(user);
            }
        }
        return results;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void saveUsers() {
        DataWriter.saveUsers(users);
    }
}