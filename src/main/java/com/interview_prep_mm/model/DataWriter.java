package com.interview_prep_mm.model;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * @author Hayden Gregoire
 */
public class DataWriter extends DataConstants {

    public static boolean saveUsers(ArrayList<User> users) {
        ArrayList<Map<String, Object>> usersJSON = new ArrayList<>();

        for (User user : users) {
            usersJSON.add(getUserJSON(user));
        }

        return writeToFile(USER_TEMP_FILE_NAME, usersJSON);
    }

    public static boolean saveUsersToFile(ArrayList<User> users) {
        ArrayList<Map<String, Object>> usersJSON = new ArrayList<>();
        for (User user : users) {
            usersJSON.add(getUserJSON(user));
        }
        return writeToFile(USER_FILE_NAME, usersJSON);
    }

    public static boolean saveQuestions(ArrayList<Question> questions) {
        ArrayList<Map<String, Object>> questionsJSON = new ArrayList<>();

        for (Question question : questions) {
            questionsJSON.add(getQuestionJSON(question));
        }

        return writeToFile(QUESTION_TEMP_FILE_NAME, questionsJSON);
    }

    private static Map<String, Object> getUserJSON(User user) {
        Map<String, Object> userJSON = new LinkedHashMap<>();

        userJSON.put(USER_ID, user.getUserId());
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
        userJSON.put(USER_IS_ADMIN, user.isAdmin());

        if (user instanceof Contributor) {
            userJSON.put(USER_TYPE, "CONTRIBUTOR");
        } else {
            userJSON.put(USER_TYPE, "PLAYER");
        }

        // Solutions
        ArrayList<Map<String, Object>> solutionsJSON = new ArrayList<>();
        if (user.getSolutions() != null) {
            for (Solution solution : user.getSolutions()) {
                solutionsJSON.add(getSolutionJSON(solution));
            }
        }
        userJSON.put(USER_SOLUTIONS, solutionsJSON);

        // Bookmarked question IDs
        ArrayList<String> ids = user.getBookmarkedQuestions();
        userJSON.put(USER_BOOKMARKED_QUESTIONS, ids != null ? ids : new ArrayList<>());

        Map<String, Object> attemptedJSON = new LinkedHashMap<>();
        if (user.getAttemptedQuestions() != null) {
            attemptedJSON.putAll(user.getAttemptedQuestions());
        }
        userJSON.put(USER_ATTEMPTED_QUESTIONS, attemptedJSON);

        return userJSON;
    }

    private static Map<String, Object> getSolutionJSON(Solution solution) {
        Map<String, Object> solutionJSON = new LinkedHashMap<>();

        solutionJSON.put(SOLUTION_CONTENT, solution.getContent());
        solutionJSON.put(SOLUTION_CODE_FILE, solution.getCodeFile());
        solutionJSON.put(SOLUTION_IMAGE_PATH, solution.getImagePath());
        solutionJSON.put(SOLUTION_SUBMITTED_AT, solution.getSubmittedAt().toString());
        solutionJSON.put(SOLUTION_TIME_SPENT, solution.getTimeSpent());
        solutionJSON.put(SOLUTION_UPVOTES, solution.getUpvotes());
        solutionJSON.put(SOLUTION_DOWNVOTES, solution.getDownvotes());

        // Author
        Map<String, Object> authorJSON = new LinkedHashMap<>();
        if (solution.getAuthor() != null) {
            authorJSON.put(USER_ID, solution.getAuthor().getUserId());
            authorJSON.put(USER_USERNAME, solution.getAuthor().getUsername());
        } else {
            authorJSON.put(USER_ID, "unknown");
            authorJSON.put(USER_USERNAME, "unknown");
        }
        solutionJSON.put(SOLUTION_AUTHOR, authorJSON);
        solutionJSON.put(SOLUTION_COMMENTS, new ArrayList<>());

        return solutionJSON;
    }

    private static Map<String, Object> getQuestionJSON(Question question) {
        Map<String, Object> questionJSON = new LinkedHashMap<>();

        questionJSON.put(QUESTION_ID, question.getQuestionId());
        questionJSON.put(QUESTION_NAME, question.getName());
        questionJSON.put(QUESTION_DESCRIPTION, question.getDescription());
        questionJSON.put(QUESTION_TYPE, question.getQuestionType().toString());

        // Tags
        ArrayList<String> tagsJSON = new ArrayList<>();
        if (question.getTags() != null) {
            tagsJSON.addAll(question.getTags());
        }
        questionJSON.put(QUESTION_TAGS, tagsJSON);

        // Hints
        ArrayList<String> hintsJSON = new ArrayList<>();
        if (question.getHints() != null) {
            hintsJSON.addAll(question.getHints());
        }
        questionJSON.put(QUESTION_HINTS, hintsJSON);

        questionJSON.put(QUESTION_DIFFICULTY, question.getDifficulty().toString());
        questionJSON.put(QUESTION_GOAL_TIME, question.getGoalTime());
        questionJSON.put(QUESTION_COURSE, question.getCourse().toString());

        // Topics
        ArrayList<String> topicsJSON = new ArrayList<>();
        if (question.getTopics() != null) {
            for (Topic topic : question.getTopics()) {
                topicsJSON.add(topic.toString());
            }
        }
        questionJSON.put(QUESTION_TOPICS, topicsJSON);

        questionJSON.put(QUESTION_CREATED_AT, question.getCreatedAt().toString());
        questionJSON.put(QUESTION_UPVOTES, question.getUpvotes());
        questionJSON.put(QUESTION_DOWNVOTES, question.getDownvotes());
        questionJSON.put(QUESTION_IS_DAILY, question.isDailyQuestion());

        questionJSON.put(QUESTION_IMAGE_PATH, question.getImagePath());
        questionJSON.put(QUESTION_TEMPLATE, question.getTemplate());
        questionJSON.put(QUESTION_CORRECT_ANSWER_INDEX, question.getCorrectAnswerIndex());

        // Choices
        ArrayList<String> choicesJSON = new ArrayList<>();
        if (question.getChoices() != null) {
            choicesJSON.addAll(question.getChoices());
        }
        questionJSON.put(QUESTION_CHOICES, choicesJSON);

        // Blanks
        ArrayList<String> blanksJSON = new ArrayList<>();
        if (question.getBlanks() != null) {
            blanksJSON.addAll(question.getBlanks());
        }
        questionJSON.put(QUESTION_BLANKS, blanksJSON);

        // Author
        Map<String, Object> authorJSON = new LinkedHashMap<>();
        if (question.getAuthor() != null) {
            authorJSON.put(USER_ID, question.getAuthor().getUserId());
            authorJSON.put(USER_USERNAME, question.getAuthor().getUsername());
        } else {
            authorJSON.put(USER_ID, "unknown");
            authorJSON.put(USER_USERNAME, "unknown");
        }
        questionJSON.put(QUESTION_AUTHOR, authorJSON);

        // Official solution
        Map<String, Object> officialSolutionJSON = new LinkedHashMap<>();
        if (question.getOfficialSolution() != null) {
            officialSolutionJSON.put(OFFICIAL_SOLUTION_CONTENT, question.getOfficialSolution().getContent());
        }
        questionJSON.put(QUESTION_OFFICIAL_SOLUTION, officialSolutionJSON);

        // Solutions
        ArrayList<Map<String, Object>> solutionsJSON = new ArrayList<>();
        if (question.getSolutions() != null) {
            for (Solution solution : question.getSolutions()) {
                solutionsJSON.add(getSolutionJSON(solution));
            }
        }
        questionJSON.put(QUESTION_SOLUTIONS, solutionsJSON);

        // Comments
        ArrayList<Map<String, Object>> commentsJSON = new ArrayList<>();
        if (question.getComments() != null) {
            for (Comment comment : question.getComments()) {
                commentsJSON.add(getCommentJSON(comment));
            }
        }
        questionJSON.put(QUESTION_COMMENTS, commentsJSON);

        return questionJSON;
    }

    private static Map<String, Object> getCommentJSON(Comment comment) {
        Map<String, Object> commentJSON = new LinkedHashMap<>();

        commentJSON.put(COMMENT_CONTENT, comment.getContent());
        commentJSON.put(COMMENT_UPVOTES, comment.getUpvotes());
        commentJSON.put(COMMENT_DOWNVOTES, comment.getDownvotes());
        commentJSON.put(COMMENT_CREATED_AT, comment.getCreatedAt().toString());

        // Author
        Map<String, Object> authorJSON = new LinkedHashMap<>();
        if (comment.getAuthor() != null) {
            authorJSON.put(USER_USERNAME, comment.getAuthor().getUsername());
        } else {
            authorJSON.put(USER_USERNAME, "unknown");
        }
        commentJSON.put(COMMENT_AUTHOR, authorJSON);

        // Nested replies
        ArrayList<Map<String, Object>> repliesJSON = new ArrayList<>();
        if (comment.getReplies() != null) {
            for (Comment reply : comment.getReplies()) {
                repliesJSON.add(getCommentJSON(reply));
            }
        }
        commentJSON.put(COMMENT_REPLIES, repliesJSON);

        return commentJSON;
    }

    private static boolean writeToFile(String fileName, ArrayList<Map<String, Object>> data) {
        try (FileWriter file = new FileWriter(fileName)) {
            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();
            file.write(gson.toJson(data));
            file.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        ArrayList<User> users = DataLoader.getUsers();
        boolean userSuccess = saveUsers(users);

        if (userSuccess) {
            System.out.println("Users saved successfully.");
        } else {
            System.out.println("Failed to save users.");
        }

        ArrayList<Question> questions = DataLoader.getQuestions();
        boolean questionSuccess = saveQuestions(questions);
        if (questionSuccess) {
            System.out.println("Questions saved successfully.");
        } else {
            System.out.println("Failed to save Questions");
        }
    }
}
