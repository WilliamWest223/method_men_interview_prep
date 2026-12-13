package com.interview_prep_mm.model;

import java.io.BufferedReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/**
 * Loads application data from the JSON data files.
 *
 * This class reads user and question data stored in the files defined in
 * {@link DataConstants}. It converts the JSON content into Java model objects
 * such as {@link User}, {@link Question}, {@link Solution}, and
 * {@link Comment}.
 *
 * The loader is used to initialize the application's in-memory data when
 * the program starts.
 * 
 * @author Jordan Chen
 * @author Hayden Gregoire
 */
public class DataLoader extends DataConstants {

    /**
     * Reads all users from the user data file.
     *
     * Each user is parsed from JSON and converted into either a
     * {@link Contributor} or {@link Player} object based on the stored user
     * type. Solutions and bookmarked question IDs are also loaded for each
     * user.
     *
     * @return an {@code ArrayList} containing all users loaded from the file;
     *         returns an empty list only when no data file exists yet.
     *         Unreadable records are skipped (original file is backed up);
     *         an unparseable file throws {@link DataLoadException}
     */

    public static ArrayList<User> getUsers() {
        ArrayList<User> users = new ArrayList<User>();

        BufferedReader reader = Database.getReaderFromFile(USER_FILE_NAME, USER_FILE_NAME_CLASSPATH);
        if (reader == null) {
            // No data file yet (first run): genuinely empty.
            return users;
        }
        JSONArray usersJSON = readArray(reader, USER_FILE_NAME);

        int skipped = 0;
        for (int i = 0; i < usersJSON.size(); i++) {
            try {
                users.add(parseUser((JSONObject) usersJSON.get(i)));
            } catch (RuntimeException e) {
                skipped++;
                System.err.println("Skipping unreadable user record #" + i + ": " + e);
            }
        }
        if (skipped > 0) {
            // The next save will not contain the skipped records, so keep the original file.
            java.nio.file.Path backup = Database.backupDataFile(USER_FILE_NAME, USER_FILE_NAME_CLASSPATH);
            System.err.println("Skipped " + skipped + " user record(s); original saved at " + backup);
        }
        return users;
    }

    private static User parseUser(JSONObject userJSON) {
        String userId = (String) userJSON.get(USER_ID);
        String username = (String) userJSON.get(USER_USERNAME);
        String passwordHash = (String) userJSON.get(USER_PASSWORD_HASH);
        String email = (String) userJSON.get(USER_EMAIL);
        LocalDate dateOfBirth = parseDate(userJSON.get(USER_DATE_OF_BIRTH));
        AccountStatus status = AccountStatus.valueOf((String) userJSON.get(USER_STATUS));
        LocalDate createdAt = parseDate(userJSON.get(USER_CREATED_AT));
        int currentStreak = toInt(userJSON.get(USER_CURRENT_STREAK));
        int longestStreak = toInt(userJSON.get(USER_LONGEST_STREAK));
        LocalDate lastActivityDate = parseDate(userJSON.get(USER_LAST_ACTIVITY_DATE));
        int questionsPerDay = toInt(userJSON.get(USER_QUESTIONS_PER_DAY));
        int currentProgress = toInt(userJSON.get(USER_CURRENT_PROGRESS));
        LocalDate goalDate = parseDate(userJSON.get(USER_GOAL_DATE));
        String userType = (String) userJSON.get(USER_TYPE);
        Object isAdminObj = userJSON.get(USER_IS_ADMIN);
        boolean isAdmin = Boolean.TRUE.equals(isAdminObj);
        if ("ADMIN".equalsIgnoreCase(userType)) {
            isAdmin = true;
        }

        // Solutions
        ArrayList<Solution> solutions = new ArrayList<>();
        JSONArray solutionsJSON = (JSONArray) userJSON.get(USER_SOLUTIONS);
        if (solutionsJSON != null) {
            for (int j = 0; j < solutionsJSON.size(); j++) {
                JSONObject solutionJSON = (JSONObject) solutionsJSON.get(j);
                Solution solution = parseSolution(solutionJSON);
                if (solution != null) {
                    solutions.add(solution);
                }
            }
        }

        // Bookmarked question IDs
        ArrayList<String> bookmarkedQuestionIds = new ArrayList<>();
        JSONArray bookmarksJSON = (JSONArray) userJSON.get(USER_BOOKMARKED_QUESTIONS);
        if (bookmarksJSON != null) {
            for (Object id : bookmarksJSON) {
                if (id instanceof String) {
                    bookmarkedQuestionIds.add((String) id);
                }
            }
        }

        HashMap<String, Integer> attemptedQuestions = new HashMap<>();
        JSONObject attemptedJSON = (JSONObject) userJSON.get(USER_ATTEMPTED_QUESTIONS);
        if (attemptedJSON != null) {
            for (Object key : attemptedJSON.keySet()) {
                Object value = attemptedJSON.get(key);
                if (key instanceof String && value instanceof Number) {
                    attemptedQuestions.put((String) key, ((Number) value).intValue());
                }
            }
        }

        User user;
        if ("CONTRIBUTOR".equalsIgnoreCase(userType) || "ADMIN".equalsIgnoreCase(userType)) {
            user = new Contributor(userId, username, passwordHash, email, dateOfBirth,
            status, createdAt, currentStreak, longestStreak, lastActivityDate,
            questionsPerDay, currentProgress, goalDate, isAdmin, solutions);
        } else {
            user = new Player(userId, username, passwordHash, email, dateOfBirth,
            status, createdAt, currentStreak, longestStreak, lastActivityDate,
            questionsPerDay, currentProgress, goalDate, isAdmin, solutions);
        }

        user.setBookmarkedQuestions(bookmarkedQuestionIds);
        user.setAttemptedQuestions(attemptedQuestions);
        if (user instanceof Player player) {
            player.setContributorApplicationStatement(
            (String) userJSON.get(USER_CONTRIBUTOR_APPLICATION_STATEMENT));
            player.setContributorApplicationFilePath(
            (String) userJSON.get(USER_CONTRIBUTOR_APPLICATION_FILE_PATH));
        }
        return user;
    }

    private static JSONArray readArray(BufferedReader reader, String name) {
        try (reader) {
            return (JSONArray) new JSONParser().parse(reader);
        } catch (Exception e) {
            // Includes malformed JSON and a non-array root. Never return a partial list.
            throw new DataLoadException("Cannot parse " + name + "; refusing to load so it is not overwritten", e);
        }
    }

    private static LocalDate parseDate(Object value) {
        return value == null ? null : LocalDate.parse((String) value);
    }

    private static int toInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(((String) value).trim());
    }

    /**
     * Reads all questions from the question data file.
     *
     * Each question is parsed from JSON and converted into a
     * {@link Question} object. Associated tags, hints, topics, and comments
     * are also loaded.
     *
     * @return an {@code ArrayList} containing all questions loaded from the
     *         file; returns an empty list if no questions are found or if an
     *         error occurs
     */

    public static ArrayList<Question> getQuestions() {
        ArrayList<Question> questions = new ArrayList<Question>();

        BufferedReader reader = Database.getReaderFromFile(QUESTION_FILE_NAME, QUESTION_FILE_NAME_CLASSPATH);
        if (reader == null) {
            return questions;
        }
        JSONArray questionsJSON = readArray(reader, QUESTION_FILE_NAME);
        int skipped = 0;
        {
            for (int i = 0; i < questionsJSON.size(); i++) {
                try {
                JSONObject questionJSON = (JSONObject) questionsJSON.get(i);

                String questionId = (String) questionJSON.get(QUESTION_ID);
                String name = (String) questionJSON.get(QUESTION_NAME);
                String description = (String) questionJSON.get(QUESTION_DESCRIPTION);
                QuestionType questionType = QuestionType.valueOf((String) questionJSON.get(QUESTION_TYPE));
                Difficulty difficulty = Difficulty.valueOf((String) questionJSON.get(QUESTION_DIFFICULTY));
                int goalTime = ((Long) questionJSON.get(QUESTION_GOAL_TIME)).intValue();
                Course course = Course.valueOf((String) questionJSON.get(QUESTION_COURSE));
                LocalDate createdAt = LocalDate.parse((String) questionJSON.get(QUESTION_CREATED_AT));
                int upvotes = ((Long) questionJSON.get(QUESTION_UPVOTES)).intValue();
                int downvotes = ((Long) questionJSON.get(QUESTION_DOWNVOTES)).intValue();
                boolean isDailyQuestion = (boolean) questionJSON.get(QUESTION_IS_DAILY);

                // Tags
                ArrayList<String> tags = new ArrayList<>();
                JSONArray tagsJSON = (JSONArray) questionJSON.get(QUESTION_TAGS);
                if (tagsJSON != null) {
                    for (Object tag : tagsJSON) {
                        tags.add((String) tag);
                    }
                }

                // Hints
                ArrayList<String> hints = new ArrayList<>();
                JSONArray hintsJSON = (JSONArray) questionJSON.get(QUESTION_HINTS);
                if (hintsJSON != null) {
                    for (Object hint : hintsJSON) {
                        hints.add((String) hint);
                    }
                }

                // Topics
                ArrayList<Topic> topics = new ArrayList<>();
                JSONArray topicsJSON = (JSONArray) questionJSON.get(QUESTION_TOPICS);
                if (topicsJSON != null) {
                    for (Object topic : topicsJSON) {
                        topics.add(Topic.valueOf((String) topic));
                    }
                }

                // Comments
                ArrayList<Comment> comments = new ArrayList<>();
                JSONArray commentsJSON = (JSONArray) questionJSON.get(QUESTION_COMMENTS);
                if (commentsJSON != null) {
                    for (int j = 0; j < commentsJSON.size(); j++) {
                        Comment comment = parseComment((JSONObject) commentsJSON.get(j));
                        if (comment != null) {
                            comments.add(comment);
                        }
                    }
                }

                String imagePath = (String) questionJSON.get(QUESTION_IMAGE_PATH);
                String template = (String) questionJSON.get(QUESTION_TEMPLATE);
                int correctAnswerIndex = ((Long) questionJSON.get(QUESTION_CORRECT_ANSWER_INDEX)).intValue();

                // Choices
                ArrayList<String> choices = new ArrayList<>();
                JSONArray choicesJSON = (JSONArray) questionJSON.get(QUESTION_CHOICES);
                if (choicesJSON != null) {
                    for (Object choice : choicesJSON) {
                        choices.add((String) choice);
                    }
                }

                // Blanks
                ArrayList<String> blanks = new ArrayList<>();
                JSONArray blanksJSON = (JSONArray) questionJSON.get(QUESTION_BLANKS);
                if (blanksJSON != null) {
                    for (Object blank : blanksJSON) {
                        blanks.add((String) blank);
                    }
                }

                // Author
                String authorUsername = null;
                JSONObject authorJSON = (JSONObject) questionJSON.get(QUESTION_AUTHOR);
                if (authorJSON != null) {
                    authorUsername = (String) authorJSON.get(USER_USERNAME);
                }

                // Official solution
                String officialSolutionContent = null;
                JSONObject officialSolutionJSON = (JSONObject) questionJSON.get(QUESTION_OFFICIAL_SOLUTION);
                if (officialSolutionJSON != null) {
                    officialSolutionContent = (String) officialSolutionJSON.get(OFFICIAL_SOLUTION_CONTENT);
                }

                Question q = new Question(questionId, name, description, questionType,
                        difficulty, goalTime, course, createdAt,
                        upvotes, downvotes, isDailyQuestion, comments,
                        tags, hints, topics);

                q.setImagePath(imagePath);
                q.setTemplate(template);
                q.setCorrectAnswerIndex(correctAnswerIndex);
                q.setChoices(choices);
                q.setBlanks(blanks);

                // Author lookup
                if (authorUsername != null) {
                    User authorUser = UserList.getInstance().findUserByUsername(authorUsername);
                    if (authorUser instanceof Contributor) {
                        q.setAuthor((Contributor) authorUser);
                    }
                }

                // Official solution
                if (officialSolutionContent != null) {
                    q.setOfficialSolution(new Solution(null, null, officialSolutionContent, null, null, null, 0, new ArrayList<>(), 0, 0));
                }

                // Solutions
                ArrayList<Solution> solutions = new ArrayList<>();
                JSONArray solutionsJSON = (JSONArray) questionJSON.get(QUESTION_SOLUTIONS);
                if (solutionsJSON != null) {
                    for (int j = 0; j < solutionsJSON.size(); j++) {
                        JSONObject solutionJSON = (JSONObject) solutionsJSON.get(j);

                        String content = (String) solutionJSON.get(SOLUTION_CONTENT);
                        String codeFile = (String) solutionJSON.get(SOLUTION_CODE_FILE);
                        String solutionImagePath = (String) solutionJSON.get(SOLUTION_IMAGE_PATH);
                        LocalDate submittedAt = LocalDate.parse((String) solutionJSON.get(SOLUTION_SUBMITTED_AT));
                        int solutionTimeSpent = ((Long) solutionJSON.get(SOLUTION_TIME_SPENT)).intValue();
                        int solutionUpvotes = ((Long) solutionJSON.get(SOLUTION_UPVOTES)).intValue();
                        int solutionDownvotes = ((Long) solutionJSON.get(SOLUTION_DOWNVOTES)).intValue();

                        // Author lookup
                        User solutionAuthor = null;
                        JSONObject solutionAuthorJSON = (JSONObject) solutionJSON.get(SOLUTION_AUTHOR);
                        if (solutionAuthorJSON != null) {
                            String solutionAuthorUsername = (String) solutionAuthorJSON.get(USER_USERNAME);
                            solutionAuthor = UserList.getInstance().findUserByUsername(solutionAuthorUsername);
                        }

                        Solution solution = new Solution(null, solutionAuthor, content, codeFile,
                                solutionImagePath, submittedAt, solutionTimeSpent, new ArrayList<>(),
                                solutionUpvotes, solutionDownvotes);
                        solutions.add(solution);
                    }
                }

                for (Solution solution : solutions) {
                    solution.setQuestion(q);
                    q.addSolution(solution);
                }

                questions.add(q);
                } catch (RuntimeException e) {
                    skipped++;
                    System.err.println("Skipping unreadable question record #" + i + ": " + e);
                }
            }

            if (skipped > 0) {
                java.nio.file.Path backup = Database.backupDataFile(QUESTION_FILE_NAME, QUESTION_FILE_NAME_CLASSPATH);
                System.err.println("Skipped " + skipped + " question record(s); original saved at " + backup);
            }

        }
        return questions;
    }

    /**
     * Parses a solution from a JSON object.
     *
     * This helper method creates a {@link Solution} object from the
     * provided JSON data. The author and question references are set to
     * {@code null} during loading and may need to be resolved later.
     *
     * @param solutionJSON the JSON object containing solution data
     * @return the parsed {@link Solution}, or {@code null} if parsing fails
     */

    private static Solution parseSolution(JSONObject solutionJSON) {
        try {
            String content = (String) solutionJSON.get(SOLUTION_CONTENT);
            String codeFile = (String) solutionJSON.get(SOLUTION_CODE_FILE);
            String imagePath = (String) solutionJSON.get(SOLUTION_IMAGE_PATH);
            LocalDate submittedAt = LocalDate.parse((String) solutionJSON.get(SOLUTION_SUBMITTED_AT));
            int timeSpent = ((Long) solutionJSON.get(SOLUTION_TIME_SPENT)).intValue();
            int upvotes = ((Long) solutionJSON.get(SOLUTION_UPVOTES)).intValue();
            int downvotes = ((Long) solutionJSON.get(SOLUTION_DOWNVOTES)).intValue();

            // author cannot be resolved during user loading — set null, resolved later
            return new Solution(null, null, content, codeFile, imagePath,
                    submittedAt, timeSpent, new ArrayList<>(), upvotes, downvotes);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Parses a comment from a JSON object.
     *
     * This helper method creates a {@link Comment} object from the
     * provided JSON data. If the comment contains replies, each reply is
     * parsed recursively and added to the parent comment.
     *
     * @param commentJSON the JSON object containing comment data
     * @return the parsed {@link Comment}, or {@code null} if parsing fails
     */

    private static Comment parseComment(JSONObject commentJSON) {
        try {
            String content = (String) commentJSON.get(COMMENT_CONTENT);
            int upvotes = ((Long) commentJSON.get(COMMENT_UPVOTES)).intValue();
            int downvotes = ((Long) commentJSON.get(COMMENT_DOWNVOTES)).intValue();
            LocalDate createdAt = LocalDate.parse((String) commentJSON.get(COMMENT_CREATED_AT));

            // Look up author by username from UserList
            User author = null;
            JSONObject authorJSON = (JSONObject) commentJSON.get(COMMENT_AUTHOR);
            if (authorJSON != null) {
                String authorUsername = (String) authorJSON.get(USER_USERNAME);
                author = UserList.getInstance().findUserByUsername(authorUsername);
            }

            Comment comment = new Comment(author, content, createdAt, upvotes, downvotes);

            // Nested replies
            JSONArray repliesJSON = (JSONArray) commentJSON.get(COMMENT_REPLIES);
            if (repliesJSON != null) {
                for (int i = 0; i < repliesJSON.size(); i++) {
                    Comment reply = parseComment((JSONObject) repliesJSON.get(i));
                    if (reply != null) {
                        comment.addReply(reply);
                    }
                }
            }

            return comment;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Tests the data loading methods by printing loaded users and questions.
     *
     * @param args command-line arguments; not used
     */

    public static void main(String[] args) {
        ArrayList<User> users = DataLoader.getUsers();
        for (User user : users) {
            System.out.println(user);
        }
        ArrayList<Question> questions = DataLoader.getQuestions();
        for (Question question : questions) {
            System.out.println(question);
        }
    }
}
