package com.model;

import com.interview_prep_mm.model.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Unit tests for {@link QuestionList}.
 * Covers add, remove, update, find by name/ID, search, and daily question.
 *
 * NOTE: QuestionList is a singleton that loads from questions.json on first
 * instantiation. Tests clear any pre-loaded seed data in setUp() so each
 * test starts with a known-empty list.
 */
public class QuestionListTest {

    /*
     * AI-ASSISTED TEST CLASS — Reasoning Table
     * Tested by: William West
     *
     * +------------------------------------------------+--------------------------------------------------------------+
     * | Test | Reasoning |
     * +------------------------------------------------+--------------------------------------------------------------+
     * | testSingletonNotNull | singleton must always return a non-null instance |
     * | testSingletonSameInstance | repeated getInstance() calls must return the same object |
     * | testAddQuestion | adding a question must increase list size by 1 |
     * | testAddQuestionNullIgnored | null question must not be added to the list |
     * | testAddQuestionDuplicateIgnored | same question object added twice should only appear once |
     * | testRemoveQuestion | removing a question must decrease list size |
     * | testRemoveQuestionNotPresent | removing an absent question should not throw|
     * | testUpdateQuestionReplacesById | update must find-by-ID and replace the object |
     * | testUpdateQuestionNullIgnored | null update should be silently ignored |
     * | testUpdateQuestionNotFoundDoesNothing | updating a question not in the list should not add it |
     * | testFindQuestionByNameFound | lookup by exact name |
     * | testFindQuestionByNameCaseInsensitive | name lookup must be case-insensitive |
     * | testFindQuestionByNameNotFound | missing name returns null |
     * | testFindQuestionByNameNull | null name returns null without throwing |
     * | testFindQuestionByIdFound | lookup by UUID |
     * | testFindQuestionByIdNotFound | missing ID returns null |
     * | testFindQuestionByIdNull | null ID returns null without throwing |
     * | testSearchByKeyword | keyword filter narrows results to matching questions
     * | testSearchByDifficulty | difficulty filter returns only matching level |
     * | testSearchByCourse | course filter returns only matching course |
     * | testSearchByTopic | topic filter returns only questions with that topic |
     * | testSearchAllNullReturnsAll | no filters should return the full question list |
     * | testSearchNoMatch | nonsense keyword should return empty list |
     * | testGetDailyQuestionEmptyListReturnsNull | empty list has no question to return — must be null |
     * | testGetDailyQuestionWithQuestions | daily question must be one of the questions in the list |
     * | testGetDailyQuestionDeterministic | same day should always return the same question |
     * | testGetQuestionsReturnsListReference | getter must return non-null reference |
     * +------------------------------------------------+--------------------------------------------------------------+
     */

    private QuestionList questionList;
    private Contributor author;
    private Question q1;
    private Question q2;

    @BeforeEach
    public void setUp() {
        TestHelper.resetAllSingletons();
        questionList = QuestionList.getInstance();

        // Clear any questions loaded from JSON so tests start clean
        questionList.getQuestions().clear();

        author = new Contributor("c1", "contrib", String.valueOf("p".hashCode()),
                "c@test.com", LocalDate.of(2000, 1, 1), AccountStatus.ACTIVE,
                LocalDate.now(), 0, 0, LocalDate.now(), 1, 0, null,
                new HashMap<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), "APPROVED", null, "B.S.", false);

        ArrayList<Topic> topics1 = new ArrayList<>();
        topics1.add(Topic.ALGORITHMS);
        q1 = new Question("Binary Search", "Implement binary search",
                QuestionType.FREE_RESPONSE, new ArrayList<>(), new ArrayList<>(),
                Difficulty.EASY, 10, Course.CSCE146, topics1, author);

        ArrayList<Topic> topics2 = new ArrayList<>();
        topics2.add(Topic.DATA_STRUCTURES);
        q2 = new Question("Stack Implementation", "Implement a stack using arrays",
                QuestionType.FREE_RESPONSE, new ArrayList<>(), new ArrayList<>(),
                Difficulty.MEDIUM, 20, Course.CSCE240, topics2, author);
    }

    // ── Singleton ─────────────────────────────────────────────

    @Test
    public void testSingletonNotNull() {
        assertNotNull(questionList);
    }

    @Test
    public void testSingletonSameInstance() {
        assertSame(questionList, QuestionList.getInstance());
    }

    // ── Add Question ──────────────────────────────────────────

    @Test
    public void testAddQuestion() {
        questionList.addQuestion(q1);
        assertEquals(1, questionList.getQuestions().size());
    }

    @Test
    public void testAddQuestionNullIgnored() {
        questionList.addQuestion(null);
        assertEquals(0, questionList.getQuestions().size());
    }

    @Test
    public void testAddQuestionDuplicateIgnored() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q1);
        assertEquals(1, questionList.getQuestions().size());
    }

    // ── Remove Question ───────────────────────────────────────

    @Test
    public void testRemoveQuestion() {
        questionList.addQuestion(q1);
        questionList.removeQuestion(q1);
        assertTrue(questionList.getQuestions().isEmpty());
    }

    @Test
    public void testRemoveQuestionNotPresent() {
        questionList.removeQuestion(q1); // should not throw
    }

    // ── Update Question ───────────────────────────────────────

    @Test
    public void testUpdateQuestionReplacesById() {
        questionList.addQuestion(q1);
        Question updated = new Question(q1.getQuestionId(), "Binary Search Updated",
                "Updated description", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.HARD,
                15, Course.CSCE146, new ArrayList<>(), author,
                LocalDate.now(), new ArrayList<>(), new ArrayList<>(),
                0, 0, false, null, null, 0, null, null);
        questionList.updateQuestion(updated);
        assertEquals("Binary Search Updated", questionList.getQuestions().get(0).getName());
    }

    @Test
    public void testUpdateQuestionNullIgnored() {
        questionList.addQuestion(q1);
        questionList.updateQuestion(null);
        assertEquals(1, questionList.getQuestions().size());
    }

    @Test
    public void testUpdateQuestionNotFoundDoesNothing() {
        questionList.addQuestion(q1);
        questionList.updateQuestion(q2); // different ID
        assertEquals(1, questionList.getQuestions().size());
        assertEquals("Binary Search", questionList.getQuestions().get(0).getName());
    }

    // ── Find by Name ──────────────────────────────────────────

    @Test
    public void testFindQuestionByNameFound() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        Question found = questionList.findQuestionByName("Binary Search");
        assertNotNull(found);
        assertEquals("Binary Search", found.getName());
    }

    @Test
    public void testFindQuestionByNameCaseInsensitive() {
        questionList.addQuestion(q1);
        Question found = questionList.findQuestionByName("binary search");
        assertNotNull(found);
    }

    @Test
    public void testFindQuestionByNameNotFound() {
        questionList.addQuestion(q1);
        assertNull(questionList.findQuestionByName("Merge Sort"));
    }

    @Test
    public void testFindQuestionByNameNull() {
        questionList.addQuestion(q1);
        assertNull(questionList.findQuestionByName(null));
    }

    // ── Find by ID ────────────────────────────────────────────

    @Test
    public void testFindQuestionByIdFound() {
        questionList.addQuestion(q1);
        Question found = questionList.findQuestionById(q1.getQuestionId());
        assertNotNull(found);
        assertSame(q1, found);
    }

    @Test
    public void testFindQuestionByIdNotFound() {
        questionList.addQuestion(q1);
        assertNull(questionList.findQuestionById("nonexistent-id"));
    }

    @Test
    public void testFindQuestionByIdNull() {
        questionList.addQuestion(q1);
        assertNull(questionList.findQuestionById(null));
    }

    // ── Search Questions ──────────────────────────────────────

    @Test
    public void testSearchByKeyword() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        ArrayList<Question> results = questionList.searchQuestions("Binary", null, null, null);
        assertEquals(1, results.size());
        assertEquals("Binary Search", results.get(0).getName());
    }

    @Test
    public void testSearchByDifficulty() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        ArrayList<Question> results = questionList.searchQuestions(null, null, null, Difficulty.MEDIUM);
        assertEquals(1, results.size());
        assertEquals("Stack Implementation", results.get(0).getName());
    }

    @Test
    public void testSearchByCourse() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        ArrayList<Question> results = questionList.searchQuestions(null, null, Course.CSCE146, null);
        assertEquals(1, results.size());
    }

    @Test
    public void testSearchByTopic() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        ArrayList<Topic> topics = new ArrayList<>();
        topics.add(Topic.ALGORITHMS);
        ArrayList<Question> results = questionList.searchQuestions(null, topics, null, null);
        assertEquals(1, results.size());
        assertEquals("Binary Search", results.get(0).getName());
    }

    @Test
    public void testSearchAllNullReturnsAll() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        ArrayList<Question> results = questionList.searchQuestions(null, null, null, null);
        assertEquals(2, results.size());
    }

    @Test
    public void testSearchNoMatch() {
        questionList.addQuestion(q1);
        ArrayList<Question> results = questionList.searchQuestions("zzzzz", null, null, null);
        assertTrue(results.isEmpty());
    }

    // ── Daily Question ────────────────────────────────────────

    @Test
    public void testGetDailyQuestionEmptyListReturnsNull() {
        Question daily = questionList.getDailyQuestion();
        assertNull(daily);
    }

    @Test
    public void testGetDailyQuestionWithQuestions() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        Question daily = questionList.getDailyQuestion();
        assertNotNull(daily);
        assertTrue(questionList.getQuestions().contains(daily));
    }

    @Test
    public void testGetDailyQuestionDeterministic() {
        questionList.addQuestion(q1);
        questionList.addQuestion(q2);
        Question first = questionList.getDailyQuestion();
        Question second = questionList.getDailyQuestion();
        assertEquals(first, second);
    }

    // ── getQuestions ──────────────────────────────────────────

    @Test
    public void testGetQuestionsReturnsListReference() {
        assertNotNull(questionList.getQuestions());
    }
}
