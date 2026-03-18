package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * @author Phoenix Toon
 */
public class Driver {

    public static void main(String[] args) {

        Facade facade = Facade.getInstance();

        System.out.println("Initializing");
        facade.initialize();
        System.out.println("Initialization complete\n");

        System.out.println("Loaded Users");
        ArrayList<User> users = DataLoader.getUsers();
        if (users.isEmpty()) {
            System.out.println("No users found");
            return;
        }
        for (User u : users) {
            System.out.println("  " + u);
        }
        System.out.println();

        System.out.println("Test: Wrong Password");
        User result = facade.login("codewarrior67", "definitelyWrongPassword123");
        if (result == null) {
            System.out.println("PASS - bad password");
        } else {
            System.out.println("FAIL - accepted a wrong password");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("Test: Unknown Username");
        result = facade.login("userThatDoesNotExist", "anyPassword");
        if (result == null) {
            System.out.println("PASS - lbad username");
        } else {
            System.out.println("FAIL - accepted an wrong username");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("Test: Correct Login");
        result = facade.login("codewarrior67", "warrior123");
        if (result != null) {
            System.out.println("PASS - login succeeded " + result.getUsername());
            System.out.println("getCurrentUser: " + facade.getCurrentUser().getUsername());
        } else {
            System.out.println("FAIL - login fail");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("Test: Logout");
        facade.logout();
        if (!facade.isLoggedIn() && facade.getCurrentUser() == null) {
            System.out.println("PASS - logout cleared current user");
        } else {
            System.out.println("FAIL - user still logged in");
        }
        System.out.println("isLoggedIn: " + facade.isLoggedIn() + "\n");

        System.out.println("Test: getCurrentUser when logged out");
        if (facade.getCurrentUser() == null) {
            System.out.println("PASS - getCurrentUser returns null\n");
        } else {
            System.out.println("FAIL - getCurrentUser returned a user\n");
        }

        System.out.println("Test: Create Valid Account");
        User newUser = facade.register("BillyBob22", "BillyLovesCS22", "Billy@gmail.com", LocalDate.parse("2004-05-15"));
        if (newUser != null) {
            System.out.println("PASS - New user added\n");
        } else {
            System.out.println("FAIL - No new user\n");
        }

        System.out.println("Test: Is new user in JSON");
        ArrayList<User> savedUsers = DataLoader.getUsers();
        boolean found = false;
        for (User u : savedUsers) {
            if (u.getUsername().equals("BillyBob22")) {
                found = true;
                break;
            }
        }
        if (found == true) {
            System.out.println("PASS - User found in JSON\n");
        } else {
            System.out.println("FAIL - User not in JSON\n");
        }

        System.out.println("Test: Create Bad Account");
        User newUserB = facade.register("", "", "", null);
        if (newUserB == null) {
            System.out.println("PASS - No new user\n");
        } else {
            System.out.println("FAIL - New user added\n");
        }
        facade.shutdown();;


        System.out.println("Test: Search Questions by Keyword");
        ArrayList<Question> keywordResults = facade.searchQuestions(new SearchCriteria("LinkedList", null, null, null));
        if (keywordResults != null && !keywordResults.isEmpty()) {
            System.out.println("PASS - Found " + keywordResults.size() + " question(s) matching 'LinkedList'");
            for (Question q : keywordResults) {
                System.out.println("  " + q.getName());
            }
        } else {
            System.out.println("FAIL - No questions found for keyword 'LinkedList'");
        }
        System.out.println();

System.out.println("Test: Search Questions by Difficulty");
ArrayList<Question> difficultyResults = facade.searchQuestions(new SearchCriteria(null, null, null, Difficulty.MEDIUM));
if (difficultyResults != null && !difficultyResults.isEmpty()) {
    System.out.println("PASS - Found " + difficultyResults.size() + " MEDIUM question(s)");
    for (Question q : difficultyResults) {
        System.out.println("  " + q.getName());
    }
} else {
    System.out.println("FAIL - No MEDIUM questions found");
}
System.out.println();

System.out.println("Test: Search Questions by Course");
ArrayList<Question> courseResults = facade.searchQuestions(new SearchCriteria(null, null, Course.CSCE146, null));
if (courseResults != null && !courseResults.isEmpty()) {
    System.out.println("PASS - Found " + courseResults.size() + " question(s) for CSCE146");
    for (Question q : courseResults) {
        System.out.println("  " + q.getName());
    }
} else {
    System.out.println("FAIL - No questions found for CSCE146");
}
System.out.println();

System.out.println("Test: Search Questions by Topic");
ArrayList<Topic> topics = new ArrayList<>();
topics.add(Topic.ALGORITHMS);
ArrayList<Question> topicResults = facade.searchQuestions(new SearchCriteria(null, topics, null, null));
if (topicResults != null && !topicResults.isEmpty()) {
    System.out.println("PASS - Found " + topicResults.size() + " question(s) for ALGORITHIMS");
    for (Question q : topicResults) {
        System.out.println("  " + q.getName());
    }
} else {
    System.out.println("FAIL - No questions found for ALGORITHIMS");
}
System.out.println();

        // Login as codewarrior67 who has a bookmark seeded in JSON
        facade.login("codewarrior67", "warrior123");

        System.out.println("Test: Get Bookmarked Questions");
        ArrayList<Question> bookmarks = facade.getBookmarkedQuestions();
        if (bookmarks != null && !bookmarks.isEmpty()) {
            System.out.println("PASS - Found " + bookmarks.size() + " bookmarked question(s)");
            for (Question q : bookmarks) {
                System.out.println("  " + q.getName() + " (id: " + q.getQuestionId() + ")");
            }
        } else {
            System.out.println("FAIL - No bookmarked questions found");
        }
        System.out.println();

        System.out.println("Test: Add Bookmark");
        ArrayList<Question> allQuestions = facade.searchQuestions(new SearchCriteria(null, null, null, null));
        Question toBookmark = null;
        for (Question q : allQuestions) {
            if (!facade.getCurrentUser().getBookmarkedQuestionIds().contains(q.getQuestionId())) {
                toBookmark = q;
                break;
            }
        }
        if (toBookmark != null) {
            facade.bookmarkQuestion(toBookmark);
            boolean added = facade.getBookmarkedQuestions().contains(toBookmark);
            System.out.println(added ? "PASS - Bookmark added: " + toBookmark.getName() : "FAIL - Bookmark not added");
        } else {
            System.out.println("SKIP - All questions already bookmarked");
        }
        System.out.println();

        System.out.println("Test: Remove Bookmark");
        ArrayList<Question> beforeRemove = facade.getBookmarkedQuestions();
        if (!beforeRemove.isEmpty()) {
            Question toRemove = beforeRemove.get(0);
            facade.removeBookmark(toRemove);
            boolean removed = !facade.getBookmarkedQuestions().contains(toRemove);
            System.out.println(removed ? "PASS - Bookmark removed: " + toRemove.getName() : "FAIL - Bookmark still present");
        } else {
            System.out.println("SKIP - No bookmarks to remove");
        }
        System.out.println();

        System.out.println("Test: Daily Question Consistency");
        Question daily1 = facade.getDailyQuestion();
        Question daily2 = facade.getDailyQuestion();
        if (daily1 == null) {
            System.out.println("FAIL - No daily question returned");
        } else if (daily1 == daily2) {
            System.out.println("PASS - Daily question is consistent: " + daily1.getName());
        } else {
            System.out.println("FAIL - Daily question changed between calls");
        }
        System.out.println();

        System.out.println("Test: Daily Question Flag");
        if (daily1 != null && daily1.isDailyQuestion()) {
            System.out.println("PASS - isDailyQuestion flag is set");
        } else {
            System.out.println("FAIL - isDailyQuestion flag not set");
        }
        System.out.println();

        facade.logout();

    }


    
}
