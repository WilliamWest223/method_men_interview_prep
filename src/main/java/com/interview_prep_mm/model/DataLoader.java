package com.interview_prep_mm.model;

import java.io.FileReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/**
 * @author Hayden Gregoire
 */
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

                users.add(new User(userId, username, passwordHash, email, dateOfBirth,
                        status, createdAt, currentStreak, longestStreak, lastActivityDate,
                        questionsPerDay, currentProgress, goalDate, isAdmin, solutions));
            }

            return users;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    public static ArrayList<Question> getQuestions() {
        ArrayList<Question> questions = new ArrayList<Question>();
    
        try {
            FileReader reader = new FileReader(QUESTION_FILE_NAME);
            JSONArray questionsJSON = (JSONArray) new JSONParser().parse(reader);
    
            for (int i = 0; i < questionsJSON.size(); i++) {
                JSONObject questionJSON = (JSONObject) questionsJSON.get(i);
    
                UUID questionId = UUID.fromString((String) questionJSON.get(QUESTION_ID));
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
    
                // Comments
                ArrayList<Comment> comments = new ArrayList<>();
                JSONArray commentsJSON = (JSONArray) questionJSON.get(QUESTION_COMMENTS);
                if (commentsJSON != null) {
                    for (int j = 0; j < commentsJSON.size(); j++) {
                        Comment comment = parseComment((JSONObject) commentsJSON.get(j));
                        if (comment != null) comments.add(comment);
                    }
                }
    
                questions.add(new Question(questionId, name, description, questionType,
                        difficulty, goalTime, course, createdAt,
                        upvotes, downvotes, isDailyQuestion, comments));
            }
    
            return questions;
    
        } catch (Exception e) {
            e.printStackTrace();
        }
    
        return questions;
    }

    private static Solution parseSolution(JSONObject solutionJSON) {
        try {
            String solutionId = (String) solutionJSON.get(SOLUTION_ID);
            String content = (String) solutionJSON.get(SOLUTION_CONTENT);
            String codeFile = (String) solutionJSON.get(SOLUTION_CODE_FILE);
            String imagePath = (String) solutionJSON.get(SOLUTION_IMAGE_PATH);
            LocalDate submittedAt = LocalDate.parse((String) solutionJSON.get(SOLUTION_SUBMITTED_AT));
            int timeSpent = ((Long) solutionJSON.get(SOLUTION_TIME_SPENT)).intValue();
            int upvotes = ((Long) solutionJSON.get(SOLUTION_UPVOTES)).intValue();
            int downvotes = ((Long) solutionJSON.get(SOLUTION_DOWNVOTES)).intValue();

            // Author
            JSONObject authorJSON = (JSONObject) solutionJSON.get(SOLUTION_AUTHOR);
            UUID authorId = UUID.fromString((String) authorJSON.get(USER_ID));
            String authorUsername = (String) authorJSON.get(USER_USERNAME);

            return new Solution(solutionId, authorId, authorUsername, content,
                    codeFile, imagePath, submittedAt, timeSpent, upvotes, downvotes);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Comment parseComment(JSONObject commentJSON) {
        try {
            String content = (String) commentJSON.get(COMMENT_CONTENT);
            int upvotes = ((Long) commentJSON.get(COMMENT_UPVOTES)).intValue();
            int downvotes = ((Long) commentJSON.get(COMMENT_DOWNVOTES)).intValue();
            LocalDate createdAt = LocalDate.parse((String) commentJSON.get(COMMENT_CREATED_AT));
    
            // Look up author by username
            User author = null;
            JSONObject authorJSON = (JSONObject) commentJSON.get(COMMENT_AUTHOR);
            if (authorJSON != null) {
                String username = (String) authorJSON.get(USER_USERNAME);
                author = UserList.getInstance().findUserByUsername(username);
            }
    
            Comment comment = new Comment(author, content, createdAt, upvotes, downvotes);
    
            // Nested replies
            JSONArray repliesJSON = (JSONArray) commentJSON.get(COMMENT_REPLIES);
            if (repliesJSON != null) {
                for (int i = 0; i < repliesJSON.size(); i++) {
                    Comment reply = parseComment((JSONObject) repliesJSON.get(i));
                    if (reply != null) comment.addReply(reply);
                }
            }
    
            return comment;
    
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //Main method for testing loading
    public static void main(String[] args) {
        ArrayList<User> users = DataLoader.getUsers();
        for (User user : users) {
            System.out.println(user);
        }
        ArrayList<Question> questions = DataLoader.getQuestions();
        for (Question question : questions) {
            System.out.println(question);
        }
// Generate a new random UUID
UUID uuid = UUID.randomUUID();

// Convert the UUID to its standard string representation (e.g., "550e8400-e29b-41d4-a716-446655440000")
String uuidAsString = uuid.toString();
System.out.println("Generated UUID: " + uuidAsString);

    }
}
