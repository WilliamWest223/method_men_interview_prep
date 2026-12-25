package com.model;

/*
 * @author Hayden Gregoire
 * +--------------------------------+-------------------------------------------------------------------------+
 * | Test                           | Reasoning                                                               |
 * +--------------------------------+-------------------------------------------------------------------------+
 * | usersTmp                       | saveUsers writes main file atomically, no stray .tmp, has username      |
 * | qsTmp                          | saveQuestions writes main file atomically, no stray .tmp, has title     |
 * | nullDob                        | null dateOfBirth -> save still succeeds (robustness)                    |
 * | nullUser                       | null User in list -> must not NPE (robustness)                          |
 * | nullQ                          | null Question in list -> must not NPE (robustness)                      |
 * | nullLastAct                    | null lastActivityDate -> save still succeeds (robustness)               |
 * +--------------------------------+-------------------------------------------------------------------------+
 */

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.DataConstants;
import com.interview_prep_mm.model.DataWriter;
import com.interview_prep_mm.model.Database;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;
import com.interview_prep_mm.model.Topic;
import com.interview_prep_mm.model.User;

public class DataWriterTest extends DataConstants {

    private final Map<Path, String> originalFileContents = new HashMap<>();
    private final Map<Path, Boolean> originalFileExists = new HashMap<>();

    @BeforeEach
    public void setUp() throws Exception {
        snapshotPath(resolvePath(USER_FILE_NAME, USER_FILE_NAME_CLASSPATH));
        snapshotPath(resolvePath(USER_TEMP_FILE_NAME, USER_FILE_NAME_CLASSPATH));
        snapshotPath(resolvePath(QUESTION_FILE_NAME, QUESTION_FILE_NAME_CLASSPATH));
        snapshotPath(resolvePath(QUESTION_TEMP_FILE_NAME, QUESTION_FILE_NAME_CLASSPATH));
    }

    @AfterEach
    public void tearDown() throws Exception {
        for (Map.Entry<Path, Boolean> entry : originalFileExists.entrySet()) {
            Path path = entry.getKey();
            boolean existed = entry.getValue();
            if (existed) {
                Files.writeString(path, originalFileContents.get(path), StandardCharsets.UTF_8);
            } else {
                Files.deleteIfExists(path);
            }
        }
    }

    @Test
    public void usersTmp() throws Exception {
        ArrayList<User> users = new ArrayList<>();
        users.add(createValidUser("writerUser"));

        boolean success = DataWriter.saveUsers(users);

        // Writes are atomic: data is staged in "<file>.tmp" and moved over the real file.
        Path usersPath = resolvePath(USER_FILE_NAME, USER_FILE_NAME_CLASSPATH);
        String content = Files.readString(usersPath, StandardCharsets.UTF_8);
        assertTrue(success);
        assertTrue(content.contains("writerUser"));
        assertFalse(Files.exists(usersPath.resolveSibling(usersPath.getFileName() + ".tmp")));
    }

    @Test
    public void qsTmp() throws Exception {
        ArrayList<Question> questions = new ArrayList<>();
        questions.add(createValidQuestion("Binary Search"));

        boolean success = DataWriter.saveQuestions(questions);

        Path questionsPath = resolvePath(QUESTION_FILE_NAME, QUESTION_FILE_NAME_CLASSPATH);
        String content = Files.readString(questionsPath, StandardCharsets.UTF_8);
        assertTrue(success);
        assertTrue(content.contains("Binary Search"));
        assertFalse(Files.exists(questionsPath.resolveSibling(questionsPath.getFileName() + ".tmp")));
    }

    @Test
    public void nullDob() {
        ArrayList<User> users = new ArrayList<>();
        User user = createValidUser("nullDob");
        user.setDateOfBirth(null);
        users.add(user);

        boolean success = DataWriter.saveUsers(users);

        assertTrue(success);
    }

    @Test
    public void nullUser() {
        ArrayList<User> users = new ArrayList<>();
        users.add(createValidUser("goodUser"));
        users.add(null);

        boolean success = DataWriter.saveUsers(users);

        assertTrue(success);
    }

    @Test
    public void nullQ() {
        ArrayList<Question> questions = new ArrayList<>();
        questions.add(createValidQuestion("Merge Sort"));
        questions.add(null);

        boolean success = DataWriter.saveQuestions(questions);

        assertTrue(success);
    }

    @Test
    public void nullLastAct() {
        ArrayList<User> users = new ArrayList<>();
        User user = createValidUser("nullActivity");
        user.setLastActivityDate(null);
        users.add(user);

        boolean success = DataWriter.saveUsers(users);

        assertTrue(success);
    }

    private void snapshotPath(Path path) throws Exception {
        boolean exists = Files.exists(path);
        originalFileExists.put(path, exists);
        if (exists) {
            originalFileContents.put(path, Files.readString(path, StandardCharsets.UTF_8));
        } else {
            originalFileContents.put(path, "");
        }
    }

    private Path resolvePath(String fileName, String classpathAnchor) {
        return Path.of(Database.resolveWritePath(fileName, classpathAnchor));
    }

    private User createValidUser(String username) {
        return new Player(
                "u-" + username,
                username,
                "hash",
                username + "@example.com",
                LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE,
                LocalDate.of(2024, 1, 1),
                1,
                2,
                LocalDate.of(2024, 1, 2),
                2,
                1,
                LocalDate.of(2024, 12, 31),
                false,
                new ArrayList<>());
    }

    private Question createValidQuestion(String name) {
        return new Question(
                "q-" + name.replace(" ", "-"),
                name,
                "Question description",
                QuestionType.FREE_RESPONSE,
                Difficulty.EASY,
                10,
                Course.CSCE146,
                LocalDate.of(2024, 1, 1),
                0,
                0,
                false,
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(List.of(Topic.ALGORITHMS)));
    }
}
