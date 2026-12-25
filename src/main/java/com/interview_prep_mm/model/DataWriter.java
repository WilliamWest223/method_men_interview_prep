package com.interview_prep_mm.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.GsonBuilder;

/**
 * Writes application data to JSON files.
 *
 * This class converts in-memory model objects such as {@link User},
 * {@link Question}, {@link Solution}, and {@link Comment} into JSON-ready map
 * structures and saves them to the file names defined in {@link DataConstants}.
 *
 * Save methods write atomically: a temp file in the same directory is moved over
 * the main data file.
 *
 * @author Hayden Gregoire
 */
public class DataWriter extends DataConstants {

    /**
     * Saves all users directly to the main user data file.
     *
     * @param users the list of users to save
     * @return {@code true} if the users were written successfully;
     * {@code false} otherwise
     */
    public static boolean saveUsers(ArrayList<User> users) {
        ArrayList<Map<String, Object>> usersJSON = new ArrayList<>();

        for (User user : users) {
            if (user == null) {
                continue;
            }
            usersJSON.add(getUserJSON(user));
        }

        return writeToFile(USER_FILE_NAME, usersJSON, USER_FILE_NAME_CLASSPATH);
    }

    /**
     * Saves all questions directly to the main question data file.
     *
     * @param questions the list of questions to save
     * @return {@code true} if the questions were written successfully;
     * {@code false} otherwise
     */
    public static boolean saveQuestions(ArrayList<Question> questions) {
        ArrayList<Map<String, Object>> questionsJSON = new ArrayList<>();

        for (Question question : questions) {
            if (question == null) {
                continue;
            }
            questionsJSON.add(getQuestionJSON(question));
        }

        return writeToFile(QUESTION_FILE_NAME, questionsJSON, QUESTION_FILE_NAME_CLASSPATH);
    }

    /**
     * Converts a {@link User} object into a JSON-ready map.
     *
     * This includes the user's basic account information, solutions, bookmarked
     * question IDs, and attempted question data.
     *
     * @param user the user to convert
     * @return a map representation of the user
     */
    private static Map<String, Object> getUserJSON(User user) {
        Map<String, Object> userJSON = new LinkedHashMap<>();

        userJSON.put(USER_ID, user.getUserId());
        userJSON.put(USER_USERNAME, user.getUsername());
        userJSON.put(USER_PASSWORD_HASH, user.getPasswordHash());
        userJSON.put(USER_EMAIL, user.getEmail());
        userJSON.put(USER_DATE_OF_BIRTH, iso(user.getDateOfBirth()));
        userJSON.put(USER_STATUS, user.getAccountStatus().toString());
        userJSON.put(USER_CREATED_AT, iso(user.getCreatedAt()));
        userJSON.put(USER_CURRENT_STREAK, user.getCurrentStreak());
        userJSON.put(USER_LONGEST_STREAK, user.getLongestStreak());
        userJSON.put(USER_LAST_ACTIVITY_DATE, iso(user.getLastActivityDate()));
        userJSON.put(USER_QUESTIONS_PER_DAY, user.getQuestionsPerDay());
        userJSON.put(USER_CURRENT_PROGRESS, user.getCurrentProgress());
        userJSON.put(USER_GOAL_DATE, iso(user.getGoalDate()));
        userJSON.put(USER_IS_ADMIN, user.isAdmin());

        if (user.isAdmin()) {
            userJSON.put(USER_TYPE, "ADMIN");
        } else if (user instanceof Contributor) {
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
        if (user instanceof Player player) {
            userJSON.put(USER_CONTRIBUTOR_APPLICATION_STATEMENT, player.getContributorApplicationStatement());
            userJSON.put(USER_CONTRIBUTOR_APPLICATION_FILE_PATH, player.getContributorApplicationFilePath());
        }

        return userJSON;
    }

    /**
     * Converts a {@link Solution} object into a JSON-ready map.
     *
     * <p>
     * The solution's author information is included when available. Comments
     * are currently written as an empty list.</p>
     *
     * @param solution the solution to convert
     * @return a map representation of the solution
     */
    private static Map<String, Object> getSolutionJSON(Solution solution) {
        Map<String, Object> solutionJSON = new LinkedHashMap<>();

        solutionJSON.put(SOLUTION_CONTENT, solution.getContent());
        solutionJSON.put(SOLUTION_CODE_FILE, solution.getCodeFile());
        solutionJSON.put(SOLUTION_IMAGE_PATH, solution.getImagePath());
        solutionJSON.put(SOLUTION_SUBMITTED_AT, iso(solution.getSubmittedAt()));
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
        ArrayList<Map<String, Object>> solutionCommentsJSON = new ArrayList<>();
        if (solution.getComments() != null) {
            for (Comment comment : solution.getComments()) {
                solutionCommentsJSON.add(getCommentJSON(comment));
            }
        }
        solutionJSON.put(SOLUTION_COMMENTS, solutionCommentsJSON);

        return solutionJSON;
    }

    /**
     * Converts a {@link Question} object into a JSON-ready map.
     *
     * <p>
     * This includes question metadata, tags, hints, topics, author information,
     * official solution data, and comments.</p>
     *
     * @param question the question to convert
     * @return a map representation of the question
     */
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

        questionJSON.put(QUESTION_CREATED_AT, iso(question.getCreatedAt()));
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

        // Sections
        ArrayList<Map<String, Object>> sectionsJSON = new ArrayList<>();
        if (question.getSections() != null) {
            for (Section section : question.getSections()) {
                Map<String, Object> sectionJSON = new LinkedHashMap<>();
                sectionJSON.put(SECTION_TITLE, section.getTitle());
                sectionJSON.put(SECTION_CONTENT, section.getContent());
                sectionsJSON.add(sectionJSON);
            }
        }
        questionJSON.put(QUESTION_SECTIONS, sectionsJSON);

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

    /**
     * Converts a {@link Comment} object into a JSON-ready map.
     *
     * This method also recursively converts any nested replies.
     *
     * @param comment the comment to convert
     * @return a map representation of the comment
     */
    private static Map<String, Object> getCommentJSON(Comment comment) {
        Map<String, Object> commentJSON = new LinkedHashMap<>();

        commentJSON.put(COMMENT_CONTENT, comment.getContent());
        commentJSON.put(COMMENT_UPVOTES, comment.getUpvotes());
        commentJSON.put(COMMENT_DOWNVOTES, comment.getDownvotes());
        commentJSON.put(COMMENT_CREATED_AT, iso(comment.getCreatedAt()));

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

    /**
     * Writes JSON-ready data to a file.
     *
     * The data is formatted using Gson with pretty printing enabled.
     *
     * @param fileName the name of the file to write to
     * @param data the JSON-ready data to write
     * @return {@code true} if the file was written successfully; {@code false}
     * otherwise
     */
    private static String iso(java.time.LocalDate date) {
        return date == null ? null : date.toString();
    }

    private static boolean writeToFile(String fileName, ArrayList<Map<String, Object>> data, String classpathAnchor) {
        Path target = Path.of(Database.resolveWritePath(fileName, classpathAnchor)).toAbsolutePath();
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            // Serialize fully before touching the disk, then write a temp file in the same
            // directory and move it over the real one, so a crash never leaves a half-written file.
            String json = new GsonBuilder().setPrettyPrinting().create().toJson(data);
            Files.createDirectories(target.getParent());
            Files.writeString(temp, json, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // best effort cleanup
            }
            return false;
        }
    }

}
