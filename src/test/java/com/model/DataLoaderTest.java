package com.model;

/*
 *  @author Hayden Gregoire
 * +--------------------------------+-------------------------------------------------------------------------+
 * | Test                           | Reasoning                                                               |
 * +--------------------------------+-------------------------------------------------------------------------+
 * | contrib                        | contributor userType deserializes as Contributor                        |
 * | player                         | player userType deserializes as Player                                  |
 * | noAdmin                        | missing isAdmin defaults to false                                       |
 * | noSols                         | missing solutions -> empty list                                         |
 * | noMarks                        | missing bookmarkedQuestions -> empty list                               |
 * | noAttempts                     | missing attemptedQuestions -> empty map                                 |
 * | validThenBad                   | invalid record after valid one -> keep only earlier valid user          |
 * | corruptFile...                | unparseable file -> DataLoadException, never a partial list             |
 * | skippedRecord...               | skipped record -> original file backed up before any later save         |
 * | badStatus                      | invalid AccountStatus enum -> empty list, no throw                      |
 * | badFirstOk                     | bad first record then valid second -> still load second (robustness)    |
 * | nullLastAct                    | null lastActivityDate -> still load user (robustness)                   |
 * | badMarkElt                     | bookmark array has non-string -> keep valid strings only (robustness)   |
 * | streakStr                      | currentStreak as numeric string -> parsed as int (robustness)           |
 * | noUserType                     | missing userType -> default Player (robustness)                         |
 * | badNestedSol                   | one malformed nested solution -> skip bad, keep good (robustness)       |
 * | badAttemptVal                  | attemptedQuestions has bad value -> keep good keys (robustness)       |
 * +--------------------------------+-------------------------------------------------------------------------+
 */

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.DataConstants;
import com.interview_prep_mm.model.DataLoadException;
import com.interview_prep_mm.model.DataLoader;
import com.interview_prep_mm.model.Database;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.User;

@SuppressWarnings("unchecked")
public class DataLoaderTest extends DataConstants {

    private Path usersPath;
    private String originalUsersJson;

    @BeforeEach
    public void setUp() throws Exception {
        usersPath = Path.of(Database.resolveWritePath(USER_FILE_NAME, USER_FILE_NAME_CLASSPATH));
        originalUsersJson = Files.readString(usersPath, StandardCharsets.UTF_8);
    }

    @AfterEach
    public void tearDown() throws Exception {
        if (originalUsersJson != null) {
            Files.writeString(usersPath, originalUsersJson, StandardCharsets.UTF_8);
        }
    }

    @Test
    public void contrib() throws Exception {
        JSONArray users = new JSONArray();
        users.add(createBaseUser("u-contrib", "aliceC", "CONTRIBUTOR"));
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.size());
        assertTrue(loaded.get(0) instanceof Contributor);
    }

    @Test
    public void player() throws Exception {
        JSONArray users = new JSONArray();
        users.add(createBaseUser("u-player", "bobP", "PLAYER"));
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.size());
        assertTrue(loaded.get(0) instanceof Player);
    }

    @Test
    public void noAdmin() throws Exception {
        JSONObject user = createBaseUser("u-defaults", "defaultsUser", "PLAYER");
        user.remove(USER_IS_ADMIN);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.size());
        assertFalse(loaded.get(0).isAdmin());
    }

    @Test
    public void noSols() throws Exception {
        JSONObject user = createBaseUser("u-no-sol", "noSolutions", "PLAYER");
        user.remove(USER_SOLUTIONS);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertTrue(loaded.get(0).getSolutions().isEmpty());
    }

    @Test
    public void noMarks() throws Exception {
        JSONObject user = createBaseUser("u-no-bookmarks", "noBookmarks", "PLAYER");
        user.remove(USER_BOOKMARKED_QUESTIONS);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertTrue(loaded.get(0).getBookmarkedQuestions().isEmpty());
    }

    @Test
    public void noAttempts() throws Exception {
        JSONObject user = createBaseUser("u-no-attempted", "noAttempted", "PLAYER");
        user.remove(USER_ATTEMPTED_QUESTIONS);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertTrue(loaded.get(0).getAttemptedQuestions().isEmpty());
    }

    @Test
    public void validThenBad() throws Exception {
        JSONObject valid = createBaseUser("u-valid", "validUser", "PLAYER");
        JSONObject invalid = createBaseUser("u-invalid", "badUser", "PLAYER");
        invalid.put(USER_DATE_OF_BIRTH, "not-a-date");

        JSONArray users = new JSONArray();
        users.add(valid);
        users.add(invalid);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.size());
        assertEquals("validUser", loaded.get(0).getUsername());
    }

    @Test
    public void corruptFileThrowsInsteadOfReturningPartialList() throws Exception {
        Files.writeString(usersPath, "[{\"userId\": \"u-1\", ", StandardCharsets.UTF_8);

        assertThrows(DataLoadException.class, DataLoader::getUsers);
    }

    @Test
    public void skippedRecordTriggersBackupOfOriginal() throws Exception {
        JSONObject invalid = createBaseUser("u-bad", "badOne", "PLAYER");
        invalid.put(USER_DATE_OF_BIRTH, "invalid-date");
        JSONArray users = new JSONArray();
        users.add(invalid);
        users.add(createBaseUser("u-ok", "okOne", "PLAYER"));
        writeUsersFixture(users);
        String original = Files.readString(usersPath, StandardCharsets.UTF_8);

        assertEquals(1, DataLoader.getUsers().size());

        try (var files = Files.list(usersPath.getParent())) {
            boolean found = files
                    .filter(f -> f.getFileName().toString().startsWith(usersPath.getFileName() + ".skipped-"))
                    .anyMatch(f -> {
                        try {
                            return Files.readString(f, StandardCharsets.UTF_8).equals(original);
                        } catch (Exception e) {
                            return false;
                        }
                    });
            assertTrue(found);
        }
    }

    @Test
    public void badStatus() throws Exception {
        JSONObject invalid = createBaseUser("u-enum", "enumUser", "PLAYER");
        invalid.put(USER_STATUS, "NOT_A_REAL_STATUS");

        JSONArray users = new JSONArray();
        users.add(invalid);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertTrue(loaded.isEmpty());
    }

    @Test
    public void badFirstOk() throws Exception {
        JSONObject invalid = createBaseUser("u-bad-first", "badFirst", "PLAYER");
        invalid.put(USER_DATE_OF_BIRTH, "invalid-date");
        JSONObject valid = createBaseUser("u-good-second", "goodSecond", "PLAYER");

        JSONArray users = new JSONArray();
        users.add(invalid);
        users.add(valid);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.size());
    }

    @Test
    public void nullLastAct() throws Exception {
        JSONObject user = createBaseUser("u-null-last", "nullLastActivity", "PLAYER");
        user.put(USER_LAST_ACTIVITY_DATE, null);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.size());
    }

    @Test
    public void badMarkElt() throws Exception {
        JSONObject user = createBaseUser("u-bad-bookmark", "bookmarkEdge", "PLAYER");
        JSONArray bookmarks = new JSONArray();
        bookmarks.add("q-1");
        bookmarks.add(42); // malformed element
        user.put(USER_BOOKMARKED_QUESTIONS, bookmarks);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.get(0).getBookmarkedQuestions().size());
    }

    @Test
    public void streakStr() throws Exception {
        JSONObject user = createBaseUser("u-string-num", "stringNumberUser", "PLAYER");
        user.put(USER_CURRENT_STREAK, "3");

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(3, loaded.get(0).getCurrentStreak());
    }

    @Test
    public void noUserType() throws Exception {
        JSONObject user = createBaseUser("u-no-type", "noTypeUser", "PLAYER");
        user.remove(USER_TYPE);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertTrue(loaded.get(0) instanceof Player);
    }

    @Test
    public void badNestedSol() throws Exception {
        JSONObject user = createBaseUser("u-bad-sol", "solutionEdge", "PLAYER");
        JSONArray solutions = new JSONArray();
        JSONObject goodSolution = new JSONObject();
        goodSolution.put(SOLUTION_CONTENT, "works");
        goodSolution.put(SOLUTION_CODE_FILE, "Main.java");
        goodSolution.put(SOLUTION_IMAGE_PATH, null);
        goodSolution.put(SOLUTION_SUBMITTED_AT, LocalDate.of(2024, 2, 10).toString());
        goodSolution.put(SOLUTION_TIME_SPENT, 12);
        goodSolution.put(SOLUTION_UPVOTES, 1);
        goodSolution.put(SOLUTION_DOWNVOTES, 0);
        solutions.add(goodSolution);

        JSONObject malformedSolution = new JSONObject();
        malformedSolution.put(SOLUTION_CONTENT, "bad-date-solution");
        malformedSolution.put(SOLUTION_CODE_FILE, "Bad.java");
        malformedSolution.put(SOLUTION_SUBMITTED_AT, "not-a-date");
        malformedSolution.put(SOLUTION_TIME_SPENT, 7);
        malformedSolution.put(SOLUTION_UPVOTES, 0);
        malformedSolution.put(SOLUTION_DOWNVOTES, 0);
        solutions.add(malformedSolution);

        user.put(USER_SOLUTIONS, solutions);
        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(1, loaded.get(0).getSolutions().size());
    }

    @Test
    public void badAttemptVal() throws Exception {
        JSONObject user = createBaseUser("u-attempt-map", "attemptMapUser", "PLAYER");
        JSONObject attempted = new JSONObject();
        attempted.put("q-good", 3);
        attempted.put("q-bad", "NaN");
        user.put(USER_ATTEMPTED_QUESTIONS, attempted);

        JSONArray users = new JSONArray();
        users.add(user);
        writeUsersFixture(users);

        ArrayList<User> loaded = DataLoader.getUsers();

        assertEquals(Integer.valueOf(3), loaded.get(0).getAttemptedQuestions().get("q-good"));
    }

    private void writeUsersFixture(JSONArray users) throws Exception {
        Files.writeString(usersPath, users.toJSONString(), StandardCharsets.UTF_8);
    }

    private JSONObject createBaseUser(String userId, String username, String userType) {
        JSONObject user = new JSONObject();
        user.put(USER_ID, userId);
        user.put(USER_USERNAME, username);
        user.put(USER_PASSWORD_HASH, "12345");
        user.put(USER_EMAIL, username + "@example.com");
        user.put(USER_DATE_OF_BIRTH, LocalDate.of(2000, 1, 2).toString());
        user.put(USER_STATUS, AccountStatus.ACTIVE.toString());
        user.put(USER_CREATED_AT, LocalDate.of(2024, 1, 1).toString());
        user.put(USER_CURRENT_STREAK, 0);
        user.put(USER_LONGEST_STREAK, 0);
        user.put(USER_LAST_ACTIVITY_DATE, LocalDate.of(2024, 1, 2).toString());
        user.put(USER_QUESTIONS_PER_DAY, 2);
        user.put(USER_CURRENT_PROGRESS, 1);
        user.put(USER_GOAL_DATE, LocalDate.of(2024, 12, 31).toString());
        user.put(USER_IS_ADMIN, false);
        user.put(USER_TYPE, userType);
        user.put(USER_SOLUTIONS, new JSONArray());
        user.put(USER_BOOKMARKED_QUESTIONS, new JSONArray());
        user.put(USER_ATTEMPTED_QUESTIONS, new JSONObject());
        return user;
    }
}
