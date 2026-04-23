package com.interview_prep_mm.model;
/**
 * @author Hayden Gregoire
 * for implementation 
 * 
 * @author Phoenix Toon
 * for stubs
 */
public abstract class DataConstants {
    // File paths
    protected static final String USER_FILE_NAME = "json/users.json";
    protected static final String USER_TEMP_FILE_NAME = "json/users_temp.json";
    protected static final String QUESTION_FILE_NAME = "json/questions.json";
    protected static final String QUESTION_TEMP_FILE_NAME = "json/questions_temp.json";

    /** Classpath anchors for JUnit; files live under {@code src/test/resources}. Leading slash = classpath root. */
    protected static final String USER_FILE_NAME_CLASSPATH = "/json/users.json";
    protected static final String QUESTION_FILE_NAME_CLASSPATH = "/json/questions.json";

    // User fields
    protected static final String USER_ID = "userId";
    protected static final String USER_USERNAME = "username";
    protected static final String USER_PASSWORD_HASH = "passwordHash";
    protected static final String USER_EMAIL = "email";
    protected static final String USER_TYPE = "userType";
    protected static final String USER_DATE_OF_BIRTH = "dateOfBirth";
    protected static final String USER_STATUS = "status";
    protected static final String USER_CREATED_AT = "createdAt";
    protected static final String USER_CURRENT_STREAK = "currentStreak";
    protected static final String USER_LONGEST_STREAK = "longestStreak";
    protected static final String USER_LAST_ACTIVITY_DATE = "lastActivityDate";
    protected static final String USER_QUESTIONS_PER_DAY = "questionsPerDay";
    protected static final String USER_CURRENT_PROGRESS = "currentProgress";
    protected static final String USER_GOAL_DATE = "goalDate";
    protected static final String USER_ATTEMPTED_QUESTIONS = "attemptedQuestions";
    protected static final String USER_IS_ADMIN = "isAdmin";
    protected static final String USER_SOLUTIONS = "solutions";
    protected static final String USER_BOOKMARKED_QUESTIONS = "bookmarkedQuestions";
    protected static final String USER_CONTRIBUTOR_APPLICATION_STATEMENT = "contributorApplicationStatement";
    protected static final String USER_CONTRIBUTOR_APPLICATION_FILE_PATH = "contributorApplicationFilePath";

    // Question fields
    protected static final String QUESTION_ID = "questionId";
    protected static final String QUESTION_NAME = "name";
    protected static final String QUESTION_DESCRIPTION = "description";
    protected static final String QUESTION_TYPE = "questionType";
    protected static final String QUESTION_TAGS = "tags";
    protected static final String QUESTION_HINTS = "hints";
    protected static final String QUESTION_DIFFICULTY = "difficulty";
    protected static final String QUESTION_GOAL_TIME = "goalTime";
    protected static final String QUESTION_COURSE = "course";
    protected static final String QUESTION_TOPICS = "topics";
    protected static final String QUESTION_AUTHOR = "author";
    protected static final String QUESTION_CREATED_AT = "createdAt";
    protected static final String QUESTION_SOLUTIONS = "solutions";
    protected static final String QUESTION_COMMENTS = "comments";
    protected static final String QUESTION_UPVOTES = "upvotes";
    protected static final String QUESTION_DOWNVOTES = "downvotes";
    protected static final String QUESTION_IS_DAILY = "isDailyQuestion";
    protected static final String QUESTION_OFFICIAL_SOLUTION = "officialSolution";
    protected static final String QUESTION_CHOICES = "choices";
    protected static final String QUESTION_CORRECT_ANSWER_INDEX = "correctAnswerIndex";
    protected static final String QUESTION_TEMPLATE = "template";
    protected static final String QUESTION_BLANKS = "blanks";
    protected static final String QUESTION_IMAGE_PATH = "imagePath";
    protected static final String QUESTION_PICTURE = "picture";
    protected static final String QUESTION_SECTIONS = "sections";

    // Solution fields
    protected static final String SOLUTION_ID = "solutionId";
    protected static final String SOLUTION_AUTHOR = "author";
    protected static final String SOLUTION_CONTENT = "content";
    protected static final String SOLUTION_CODE_FILE = "codeFile";
    protected static final String SOLUTION_IMAGE_PATH = "imagePath";
    protected static final String SOLUTION_SUBMITTED_AT = "submittedAt";
    protected static final String SOLUTION_TIME_SPENT = "timeSpent";
    protected static final String SOLUTION_UPVOTES = "upvotes";
    protected static final String SOLUTION_DOWNVOTES = "downvotes";
    protected static final String SOLUTION_COMMENTS = "comments";

    // Comment fields
    protected static final String COMMENT_ID = "commentId";
    protected static final String COMMENT_AUTHOR = "author";
    protected static final String COMMENT_CONTENT = "content";
    protected static final String COMMENT_UPVOTES = "upvotes";
    protected static final String COMMENT_DOWNVOTES = "downvotes";
    protected static final String COMMENT_CREATED_AT = "createdAt";
    protected static final String COMMENT_REPLIES = "comments";

    // Section fields
    protected static final String SECTION_TITLE = "title";
    protected static final String SECTION_CONTENT = "content";

    // Official solution fields
    protected static final String OFFICIAL_SOLUTION_ID = "solutionId";
    protected static final String OFFICIAL_SOLUTION_CONTENT = "content";
}