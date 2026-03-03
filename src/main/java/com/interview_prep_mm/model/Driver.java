package com.interview_prep_mm.model;

import java.util.ArrayList;
/**
 * @author Phoenix Toon
 */
public class Driver {

    public static void main(String[] args) {

        Facade facade = Facade.getInstance();

        System.out.println("=== Initializing ===");
        facade.initialize();
        System.out.println("Initialization complete.\n");

        System.out.println("=== Loaded Users ===");
        ArrayList<User> users = DataLoader.getUsers();
        if (users.isEmpty()) {
            System.out.println("No users found in json/users.json.");
            return;
        }
        for (User u : users) {
            System.out.println("  " + u);
        }
        System.out.println();

        System.out.println("=== Test: Wrong Password ===");
        User result = facade.login("codewarrior67", "definitelyWrongPassword123!");
        if (result == null) {
            System.out.println("PASS - login correctly rejected bad password.");
        } else {
            System.out.println("FAIL - login accepted a wrong password!");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("=== Test: Unknown Username ===");
        result = facade.login("userThatDoesNotExist", "anyPassword");
        if (result == null) {
            System.out.println("PASS - login correctly rejected unknown username.");
        } else {
            System.out.println("FAIL - login accepted an unknown username!");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("=== Test: Correct Login (codewarrior67) ===");
        result = facade.login("codewarrior67", "warrior123");
        if (result != null) {
            System.out.println("PASS - login succeeded for: " + result.getUsername());
            System.out.println("getCurrentUser: " + facade.getCurrentUser().getUsername());
        } else {
            System.out.println("FAIL - login rejected. Make sure users.json has:");
            System.out.println("       \"passwordHash\": \"1180409264\" for codewarrior67");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("=== Test: Logout ===");
        facade.logout();
        if (!facade.isLoggedIn() && facade.getCurrentUser() == null) {
            System.out.println("PASS - logout cleared current user.");
        } else {
            System.out.println("FAIL - user still logged in after logout!");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("=== Test: Correct Login (ILOVECOMPSCI) ===");
        result = facade.login("ILOVECOMPSCI", "compsci123");
        if (result != null) {
            System.out.println("PASS - login succeeded for: " + result.getUsername());
            System.out.println("getCurrentUser: " + facade.getCurrentUser().getUsername());
        } else {
            System.out.println("FAIL - login rejected. Make sure users.json has:");
            System.out.println("       \"passwordHash\": \"-343029944\" for ILOVECOMPSCI");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        facade.logout();
        System.out.println("=== Test: getCurrentUser when logged out ===");
        if (facade.getCurrentUser() == null) {
            System.out.println("PASS - getCurrentUser correctly returns null.\n");
        } else {
            System.out.println("FAIL - getCurrentUser returned a user after logout!\n");
        }

        System.out.println("=== All tests complete ===");
    }
}