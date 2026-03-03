package com.interview_prep_mm.model;
import java.util.ArrayList;
/**
 * @author Phoenix Toon
 */
public class UserList {

    private static UserList instance;
    
    private ArrayList<User> users;

    private UserList() {
        users = new ArrayList<User>();
    }

    public static UserList getInstance() {
        if (instance == null) {
            instance = new UserList();
        }
        return instance;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void addUser(User user) {

    }

    public void removeUser(User user) {

    }

    public void updateUser(User user) {

    }

    public User findUserByUsername(String username) {
        return null;
    }

    public User findUserByEmail(String email) {
        return null;
    }

    public ArrayList<User> searchUsers(String username, String email) {
        return null;
    }
}
