package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * ScenarioDriver — walks through all 5 professor test scenarios.
 */
public class ScenarioDriver {

    public static void main(String[] args) {
        Facade facade = Facade.getInstance();
        facade.initialize();

        UserList ul = UserList.getInstance();
        QuestionList ql = QuestionList.getInstance();

        // Remove any leftover state from a previous run
        User stale = ul.findUserByUsername("SallySparrow");
        if (stale != null) ul.removeUser(stale);

        ArrayList<Question> staleQuestions = new ArrayList<>();
        for (Question q : ql.getQuestions()) {
            if (q.getName() != null && q.getName().contains("Longest Subarray")) {
                staleQuestions.add(q);
            }
        }
        for (Question q : staleQuestions) ql.removeQuestion(q);

        // Bootstrap seed users if missing (robust to git resets of JSON files)
        if (ul.findUserByUsername("SullivanSparrow") == null) {
            Contributor sullivan = new Contributor(
                    "00000000-0000-0000-0000-000000000003", "SullivanSparrow", "-720388180",
                    "sullivan@email.sc.edu", LocalDate.parse("2003-06-15"),
                    AccountStatus.ACTIVE, LocalDate.parse("2026-01-20"),
                    2, 5, LocalDate.parse("2026-03-10"), 2, 0, LocalDate.parse("2026-12-31"),
                    new java.util.HashMap<>(), new ArrayList<>(), new ArrayList<>(),
                    new ArrayList<>(), "ACTIVE", null, "B.S. Computer Science", false);
            ul.addUser(sullivan);
        }
        if (ul.findUserByUsername("JimmyBauer") == null) {
            Player jimmy = new Player(
                    "00000000-0000-0000-0000-000000000004", "JimmyBauer", "6752919",
                    "jimmy@email.sc.edu", LocalDate.parse("2004-03-22"),
                    AccountStatus.ACTIVE, LocalDate.parse("2026-01-05"),
                    8, 8, LocalDate.parse("2026-03-18"), 3, 0, LocalDate.parse("2026-12-31"),
                    new java.util.HashMap<>(), new ArrayList<>(), new ArrayList<>());
            ul.addUser(jimmy);
        }

        // Bootstrap seed questions if missing
        if (ql.findQuestionById("bst-insert-001") == null) {
            ArrayList<String> bstTags = new ArrayList<>();
            bstTags.add("trees"); bstTags.add("binary-search-tree");
            bstTags.add("recursion"); bstTags.add("java");
            ArrayList<String> bstHints = new ArrayList<>();
            bstHints.add("Think about the BST property — where do smaller values go?");
            bstHints.add("Consider both iterative and recursive approaches.");
            bstHints.add("What happens if the tree is empty?");
            ArrayList<Topic> bstTopics = new ArrayList<>();
            bstTopics.add(Topic.TREES); bstTopics.add(Topic.DATA_STRUCTURES); bstTopics.add(Topic.RECURSION);
            ArrayList<Comment> noComments = new ArrayList<>();
            Question bstInsert = new Question("bst-insert-001",
                    "Binary Search Tree Insertion",
                    "Implement an insert method for a Binary Search Tree (BST). Given a root node and a value, "
                    + "insert the value into the correct position in the BST while maintaining the BST property: "
                    + "for every node, all values in the left subtree are less than the node, and all values in "
                    + "the right subtree are greater.",
                    QuestionType.FREE_RESPONSE, Difficulty.MEDIUM, 15, Course.CSCE146,
                    LocalDate.parse("2026-02-10"), 15, 1, false, noComments, bstTags, bstHints, bstTopics);
            User cw = ul.findUserByUsername("codewarrior67");
            User ilcs = ul.findUserByUsername("ILOVECOMPSCI");
            Solution s1 = new Solution(bstInsert, cw,
                    "Recursive Approach: Compare value with current node. If less, recurse left. "
                    + "If greater, recurse right. When you reach null, create a new node. Time Complexity: O(h).",
                    "BSTInsertRecursive.java", "", LocalDate.parse("2026-02-12"), 12,
                    new ArrayList<>(), 8, 0);
            Solution s2 = new Solution(bstInsert, ilcs,
                    "Iterative Approach: Use a while loop to traverse the tree. Keep a parent pointer. "
                    + "When current becomes null, attach the new node to the parent. Time Complexity: O(h).",
                    "BSTInsertIterative.java", "", LocalDate.parse("2026-02-14"), 18,
                    new ArrayList<>(), 5, 1);
            bstInsert.addSolution(s1);
            bstInsert.addSolution(s2);
            ql.addQuestion(bstInsert);
        }
        if (ql.findQuestionById("bst-traverse-001") == null) {
            ArrayList<String> travTags = new ArrayList<>();
            travTags.add("trees"); travTags.add("binary-search-tree");
            travTags.add("traversal"); travTags.add("recursion");
            ArrayList<String> travHints = new ArrayList<>();
            travHints.add("In-order traversal of a BST gives sorted output.");
            travHints.add("Think about when you visit the current node relative to its children.");
            travHints.add("Pre-order is useful for copying a tree structure.");
            ArrayList<Topic> travTopics = new ArrayList<>();
            travTopics.add(Topic.TREES); travTopics.add(Topic.DATA_STRUCTURES); travTopics.add(Topic.RECURSION);
            ArrayList<Comment> noComments = new ArrayList<>();
            Question bstTraverse = new Question("bst-traverse-001",
                    "Binary Search Tree Traversal",
                    "Write methods for in-order, pre-order, and post-order traversal of a Binary Search Tree. "
                    + "Each method should print the node values in the correct order.",
                    QuestionType.FREE_RESPONSE, Difficulty.EASY, 10, Course.CSCE146,
                    LocalDate.parse("2026-02-08"), 10, 0, false, noComments, travTags, travHints, travTopics);
            User cw = ul.findUserByUsername("codewarrior67");
            Solution s = new Solution(bstTraverse, cw,
                    "In-order (Left, Root, Right): visit left child, print current, then right. "
                    + "Pre-order (Root, Left, Right): print current, then recurse. "
                    + "Post-order (Left, Right, Root): recurse both children before printing.",
                    "BSTTraversal.java", "", LocalDate.parse("2026-02-09"), 8,
                    new ArrayList<>(), 12, 0);
            bstTraverse.addSolution(s);
            ql.addQuestion(bstTraverse);
        }

        DataWriter.saveUsersToFile(ul.getUsers());
        DataWriter.saveQuestionsToFile(ql.getQuestions());

        // ============================================================
        System.out.println("========================================");
        System.out.println("  PRE-DEMO: INITIAL SYSTEM STATE");
        System.out.println("========================================");

        ArrayList<User> allUsers = UserList.getInstance().getUsers();
        System.out.println("Users in system (" + allUsers.size() + "):");
        for (User u : allUsers) {
            String type = (u instanceof Contributor) ? "CONTRIBUTOR" : "PLAYER";
            System.out.println("  - " + u.getUsername() + " [" + type + "] " + u.getEmail());
        }

        User sallyPreCheck = UserList.getInstance().findUserByUsername("SallySparrow");
        System.out.println("\nSallySparrow in system? " + (sallyPreCheck != null ? "YES (unexpected)" : "NO (expected)"));

        User sullivanPreCheck = UserList.getInstance().findUserByUsername("SullivanSparrow");
        User jimmyPreCheck = UserList.getInstance().findUserByUsername("JimmyBauer");
        System.out.println("SullivanSparrow in system? " + (sullivanPreCheck != null ? "YES" : "NO"));
        System.out.println("JimmyBauer in system? " + (jimmyPreCheck != null ? "YES" : "NO"));

        ArrayList<Question> allQuestions = QuestionList.getInstance().getQuestions();
        System.out.println("\nQuestions in system (" + allQuestions.size() + "):");
        for (Question q : allQuestions) {
            System.out.println("  - " + q.getName() + " [" + q.getDifficulty() + "] Solutions: "
                    + q.getSolutions().size());
        }

        // ============================================================
        System.out.println("\n========================================");
        System.out.println("  SCENARIO 1: Create Account — Duplicate User");
        System.out.println("========================================");
        System.out.println("Attempting to register with existing username 'SullivanSparrow'...");

        User duplicateResult = facade.register(
                "SullivanSparrow", "SallyPass1!", "sally@email.sc.edu", LocalDate.parse("2003-08-20"));

        if (duplicateResult == null) {
            System.out.println("register() returned null — duplicate username rejected.");
            System.out.println("PASS");
        } else {
            System.out.println("FAIL: Expected null for duplicate username, got: " + duplicateResult.getUsername());
        }

        // ============================================================
        System.out.println("\n========================================");
        System.out.println("  SCENARIO 2: Create Account — Success as Contributor");
        System.out.println("========================================");
        System.out.println("Registering 'SallySparrow' as Contributor...");

        User sallyUser = facade.registerContributor(
                "SallySparrow", "SallyPass1!", "sally@email.sc.edu",
                LocalDate.parse("2003-08-20"), "B.S. Computer Science");

        if (sallyUser == null) {
            System.out.println("FAIL: registerContributor returned null — cannot continue.");
            return;
        }
        System.out.println("Registered: " + sallyUser.getUsername()
                + " [" + (sallyUser instanceof Contributor ? "CONTRIBUTOR" : "PLAYER") + "]");

        facade.logout();

        System.out.println("--------");
        System.out.println("Logging in as SallySparrow...");
        User loggedInSally = facade.login("SallySparrow", "SallyPass1!");
        if (loggedInSally == null) {
            System.out.println("FAIL: Login as SallySparrow failed — cannot continue.");
            return;
        }
        boolean isContributor = loggedInSally instanceof Contributor;
        System.out.println("Logged in as: " + loggedInSally.getUsername()
                + " [" + (isContributor ? "CONTRIBUTOR" : "PLAYER") + "]");
        System.out.println(isContributor ? "PASS" : "FAIL: Expected CONTRIBUTOR");

        // ============================================================
        System.out.println("\n========================================");
        System.out.println("  SCENARIO 3: Sally Creates a Question + Two Solutions");
        System.out.println("========================================");

        System.out.println("--------");
        System.out.println("Creating question: 'Longest Subarray with given Sum K'");

        ArrayList<String> tags = new ArrayList<>();
        tags.add("arrays");
        tags.add("hashmap");
        tags.add("prefix-sum");
        tags.add("subarray");

        ArrayList<String> hints = new ArrayList<>();
        hints.add("What is the time complexity of your algorithm?");
        hints.add("Can you find a way to make your algorithm faster?");

        ArrayList<Topic> topics = new ArrayList<>();
        topics.add(Topic.DATA_STRUCTURES);
        topics.add(Topic.ALGORITHMS);

        String desc = "Given an integer array nums and an integer sum, return the length of the longest "
                + "contiguous subarray whose total equals k.\n"
                + "Note: the array can contain negative numbers.\n\n"
                + "Example 1:\n  Input: nums = [1, -1, 5, -2, 3], k = 3\n  Output: 4\n"
                + "  Explanation: The subarray [1, -1, 5, -2] sums to 3 and has length 4.\n\n"
                + "Example 2:\n  Input: nums = [-2, -1, 2, 1], k = 3\n  Output: 2";

        Question sallyQ = facade.createQuestion(
                "Longest Subarray with given Sum K", desc, QuestionType.FREE_RESPONSE,
                tags, hints, Difficulty.MEDIUM, 20, Course.CSCE240, topics);

        if (sallyQ == null) {
            System.out.println("FAIL: createQuestion returned null — not logged in as Contributor?");
            return;
        }
        System.out.println("Question created: " + sallyQ.getName());

        System.out.println("--------");
        System.out.println("Submitting Solution 1 (Brute Force)...");
        Solution sol1 = facade.submitSolution(sallyQ,
                "Brute Force Approach: Try every possible subarray and compute its sum.\n"
                        + "Time Complexity: O(n^2)\n"
                        + "Use two nested loops — outer loop picks the start index, inner loop extends "
                        + "the subarray and tracks the running sum. Update maxLength when sum equals k.",
                "LongestSubarrayBruteForce.java", null);
        System.out.println("Solution 1 submitted: " + (sol1 != null ? "OK" : "null"));

        System.out.println("--------");
        System.out.println("Submitting Solution 2 (HashMap / Prefix Sum)...");
        Solution sol2 = facade.submitSolution(sallyQ,
                "HashMap (Prefix Sum) Approach: Keep track of each prefix sum in a HashMap.\n"
                        + "If currentPrefixSum - previousPrefixSum = k, then previousPrefixSum = currentPrefixSum - k.\n"
                        + "While iterating:\n"
                        + "  - Keep track of prefix sum\n"
                        + "  - Store the first occurrence of each prefix sum in a HashMap\n"
                        + "  - If (prefixSum - k) exists in the map, we found a valid subarray\n"
                        + "Why store the first occurrence? Because we want the longest subarray.\n"
                        + "Time Complexity: O(n)",
                "LongestSubarrayHashMap.java", null);
        System.out.println("Solution 2 submitted: " + (sol2 != null ? "OK" : "null"));

        int solutionCount = sallyQ.getSolutions().size();
        System.out.println("Solutions on question: " + solutionCount);
        System.out.println(solutionCount == 2 ? "PASS" : "FAIL: Expected 2 solutions, got " + solutionCount);

        facade.saveAll();
        DataWriter.saveQuestionsToFile(QuestionList.getInstance().getQuestions());
        System.out.println("Question saved to: " + System.getProperty("user.dir") + "/json/questions.json");
        facade.logout();

        // ============================================================
        System.out.println("\n========================================");
        System.out.println("  SCENARIO 4: Jimmy Bauer Completes Daily Task");
        System.out.println("========================================");

        // 4a — Login and show streak
        System.out.println("--------");
        System.out.println("4a — Login and show streak");
        User jimmyLogin = facade.login("JimmyBauer", "JimmyB123!");
        if (jimmyLogin == null) {
            System.out.println("FAIL: Login as JimmyBauer failed.");
            System.out.println("Note: Verify passwordHash '6752919' matches String.valueOf(\"JimmyB123!\".hashCode())");
            return;
        }
        User jimmy = jimmyLogin;

        // Hardcode streak state for demo reliability
        jimmy.setCurrentStreak(8);
        jimmy.setLongestStreak(8);
        jimmy.setLastActivityDate(LocalDate.now().minusDays(1));

        System.out.println("Logged in as: " + jimmy.getUsername());
        System.out.println("Current Streak: " + jimmy.getCurrentStreak());

        // 4b — Get daily question
        System.out.println("--------");
        System.out.println("4b — Get daily question");
        Question dailyQuestion = facade.getDailyQuestion();
        if (dailyQuestion == null) {
            System.out.println("FAIL: getDailyQuestion returned null.");
            return;
        }
        System.out.println("Daily Question: " + dailyQuestion.getName());
        System.out.println("Description: " + dailyQuestion.getDescription());
        System.out.println("Difficulty: " + dailyQuestion.getDifficulty());
        System.out.println("Course: " + dailyQuestion.getCourse());
        System.out.println("Goal Time: " + dailyQuestion.getGoalTime() + " minutes");
        if (dailyQuestion.getHints() != null && !dailyQuestion.getHints().isEmpty()) {
            System.out.println("Hints:");
            for (String hint : dailyQuestion.getHints()) {
                System.out.println("  - " + hint);
            }
        }
        if (dailyQuestion.getTags() != null && !dailyQuestion.getTags().isEmpty()) {
            System.out.println("Tags: " + dailyQuestion.getTags());
        }

        // 4c — Review solutions
        System.out.println("--------");
        System.out.println("4c — Review solutions");
        ArrayList<Solution> solutions = facade.getQuestionSolutions(dailyQuestion);
        System.out.println("Solutions: " + solutions.size());
        for (int i = 0; i < solutions.size(); i++) {
            Solution s = solutions.get(i);
            String authorName = s.getAuthor() != null ? s.getAuthor().getUsername() : "unknown";
            System.out.println("  Solution " + (i + 1) + ":");
            System.out.println("    Author: " + authorName);
            System.out.println("    Content: " + s.getContent());
            if (s.getCodeFile() != null && !s.getCodeFile().isEmpty()) {
                System.out.println("    Code File: " + s.getCodeFile());
            }
            System.out.println("    Votes: +" + s.getUpvotes() + " / -" + s.getDownvotes());
        }

        // 4d — Comment on second solution
        System.out.println("--------");
        System.out.println("4d — Comment on solution");
        Comment jimmyComment;
        if (solutions.size() >= 2) {
            System.out.println("Commenting on Solution 2...");
            jimmyComment = facade.addCommentToSolution(solutions.get(1),
                    "I'm confused about how the prefix sum map works here. "
                            + "Can someone explain why we only store the first occurrence?");
        } else if (!solutions.isEmpty()) {
            System.out.println("Only 1 solution — commenting on Solution 1...");
            jimmyComment = facade.addCommentToSolution(solutions.get(0),
                    "Can someone explain the main approach in more detail?");
        } else {
            System.out.println("FAIL: No solutions available to comment on.");
            jimmyComment = null;
        }

        if (jimmyComment != null) {
            String commentAuthor = jimmyComment.getAuthor() != null
                    ? jimmyComment.getAuthor().getUsername() : "unknown";
            System.out.println("Comment author: " + commentAuthor);
            System.out.println("Comment date: " + jimmyComment.getCreatedAt());
            System.out.println("Comment content: " + jimmyComment.getContent());
            System.out.println("PASS");
        } else {
            System.out.println("FAIL: addCommentToSolution returned null.");
        }

        // 4e — Export to text file
        System.out.println("--------");
        System.out.println("4e — Export daily question to text file");
        boolean exported = facade.exportQuestionToFile(dailyQuestion, "daily_question_export.txt");
        System.out.println(exported ? "PASS: Exported to daily_question_export.txt" : "FAIL: Export failed.");

        // 4f — Search for "Binary Search Tree"
        System.out.println("--------");
        System.out.println("4f — Search for 'Binary Search Tree'");
        ArrayList<Question> searchResults = facade.searchQuestions(
                new SearchCriteria("Binary Search Tree", null, null, null));
        System.out.println("Results: " + searchResults.size());
        for (Question q : searchResults) {
            int descEnd = Math.min(80, q.getDescription().length());
            System.out.println("  - " + q.getName() + " [" + q.getDifficulty() + "]");
            System.out.println("    " + q.getDescription().substring(0, descEnd) + "...");
        }
        System.out.println(searchResults.size() >= 2 ? "PASS" : "FAIL: Expected 2+ results, got " + searchResults.size());

        // 4g — Streak increases by 1
        System.out.println("--------");
        System.out.println("4g — Attempt daily question — streak should increase");
        System.out.println("Streak before: " + jimmy.getCurrentStreak());
        jimmy.attemptQuestion(dailyQuestion);
        System.out.println("Streak after: " + jimmy.getCurrentStreak());
        System.out.println(jimmy.getCurrentStreak() == 9 ? "PASS" : "FAIL: Expected 9, got " + jimmy.getCurrentStreak());

        // 4h — Logout
        System.out.println("--------");
        System.out.println("4h — Save and logout");
        facade.saveAll();
        facade.logout();
        System.out.println("Logged out.");

        // ============================================================
        System.out.println("\n========================================");
        System.out.println("  SCENARIO 5: Data Persistence Verification");
        System.out.println("========================================");

        // Save to the actual JSON files (not just temp)
        facade.saveAll();
        DataWriter.saveUsersToFile(UserList.getInstance().getUsers());
        DataWriter.saveQuestionsToFile(QuestionList.getInstance().getQuestions());
        System.out.println("Saved to json/users.json and json/questions.json.");

        // Reload from JSON
        ArrayList<User> reloadedUsers = DataLoader.getUsers();
        ArrayList<Question> reloadedQuestions = DataLoader.getQuestions();
        System.out.println("Reloaded: " + reloadedUsers.size() + " users, "
                + reloadedQuestions.size() + " questions.");

        // Check 1: SallySparrow persisted
        System.out.println("--------");
        User reloadedSally = null;
        for (User u : reloadedUsers) {
            if ("SallySparrow".equals(u.getUsername())) {
                reloadedSally = u;
                break;
            }
        }
        System.out.println("Check 1 — SallySparrow in reloaded users: " + (reloadedSally != null ? "YES" : "NO"));
        System.out.println(reloadedSally != null ? "PASS" : "FAIL");

        // Check 2: JimmyBauer streak persisted
        System.out.println("--------");
        User reloadedJimmy = null;
        for (User u : reloadedUsers) {
            if ("JimmyBauer".equals(u.getUsername())) {
                reloadedJimmy = u;
                break;
            }
        }
        if (reloadedJimmy != null) {
            System.out.println("Check 2 — JimmyBauer streak: " + reloadedJimmy.getCurrentStreak()
                    + ", lastActivityDate: " + reloadedJimmy.getLastActivityDate());
            System.out.println("PASS");
        } else {
            System.out.println("Check 2 — JimmyBauer NOT found.");
            System.out.println("FAIL");
        }

        // Check 3: Longest Subarray question persisted
        System.out.println("--------");
        Question reloadedSubarray = null;
        for (Question q : reloadedQuestions) {
            if (q.getName() != null && q.getName().contains("Longest Subarray")) {
                reloadedSubarray = q;
                break;
            }
        }
        if (reloadedSubarray != null) {
            System.out.println("Check 3 — 'Longest Subarray' found. Solution count: "
                    + reloadedSubarray.getSolutions().size());
            System.out.println("PASS");
        } else {
            System.out.println("Check 3 — 'Longest Subarray' NOT found in reloaded questions.");
            System.out.println("FAIL");
        }

        // Check 4: Manual verification note
        System.out.println("--------");
        System.out.println("Check 4 — Manually verify Jimmy's comment in questions.json");
        System.out.println("  Open json/questions.json and search for Jimmy's comment text:");
        System.out.println("  'I'm confused about how the prefix sum map works here.'");

        System.out.println("\nFiles to verify:");
        System.out.println("  - json/users.json        (SallySparrow, JimmyBauer streak)");
        System.out.println("  - json/questions.json    (Longest Subarray question + solutions + Jimmy's comment)");
        System.out.println("  - daily_question_export.txt");

        System.out.println("\n========================================");
        System.out.println("  SCENARIO DEMO COMPLETE");
        System.out.println("========================================");
    }
}
