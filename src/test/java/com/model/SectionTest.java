package com.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;
import com.interview_prep_mm.model.Section;
import com.interview_prep_mm.model.Solution;

/**
 * @author Phoenix Toon
 * Unit tests for Section, {@link Section}
 *
 * +----------------------------------------------+--------------------------------------------------------------+
 * | Test                                         | Reasoning                                                    |
 * +----------------------------------------------+--------------------------------------------------------------+
 * | testConstructorWithQuestion_titleIsSet       | title must be stored so sections can be identified           |
 * | testConstructorWithQuestion_questionIsSet    | question reference must be kept to link content to prompt    |
 * | testConstructorWithQuestion_solutionsEmpty   | fresh section should have no solutions yet                   |
 * | testConstructorWithQuestion_contentEmpty     | question-based section has no free text, starts blank        |
 * | testConstructorWithSolutions_titleIsSet      | title must be stored regardless of which constructor is used |
 * | testConstructorWithSolutions_solutionsAreSet | passed-in solutions must all be stored in the list           |
 * | testConstructorWithSolutions_contentEmpty    | solutions-based section has no free text, starts blank       |
 * | testConstructorWithContent_titleIsSet        | title must be stored for content-only sections too           |
 * | testConstructorWithContent_contentIsSet      | content string must be stored so it can be displayed         |
 * | testConstructorWithContent_solutionsEmpty    | content-only section should start with no solutions          |
 * | testAddSolution_increasesSizeByOne           | adding a solution must grow the list by exactly one          |
 * | testAddSolution_solutionIsPresent            | added solution must actually be retrievable from the list    |
 * | testAddSolution_multipleSolutions            | section must hold more than one solution at a time           |
 * | testAddSolution_duplicateIgnored             | same solution added twice must not appear twice in the list  |
 * | testAddSolution_nullIgnored                  | null solution must not be inserted or cause a crash          |
 * | testRemoveSolution_decreasesSizeByOne        | removing a solution must shrink the list by exactly one      |
 * | testRemoveSolution_solutionIsAbsent          | removed solution must no longer be findable in the list      |
 * | testRemoveSolution_notPresent_doesNothing    | removing something never added must not throw or corrupt     |
 * | testRemoveSolution_onlyRemovesTarget         | removing one solution must leave all others untouched        |
 * | testToString_containsTitle                   | title must appear in output so section is identifiable       |
 * | testToString_containsSolutionCount           | solution count in output to verify section state at a glance |
 * | testToString_emptySectionShowsZero           | empty section must show zero so count is always presnt       |
 * +----------------------------------------------+--------------------------------------------------------------+
 */
public class SectionTest {

    // Helpers

    /** Builds a minimal Question that does not depend on JSON data. */
    private Question makeQuestion(String id, String name) {
        return new Question(
                id, name, "desc", QuestionType.FREE_RESPONSE,
                Difficulty.EASY, 10, Course.CSCE146, LocalDate.now(),
                0, 0, false, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    /** Builds a minimal Player to use as a solution author. */
    private Player makePlayer(String id, String username) {
        return new Player(
                id, username, String.valueOf("pass".hashCode()),
                username + "@test.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }

    /** Builds a minimal Solution tied to a question and player. */
    private Solution makeSolution(Question question, Player author, String content, int timeSpent) {
        return new Solution(
                question, author, content, null, null, LocalDate.now(), timeSpent,
                new ArrayList<>(), 0, 0);
    }

    // Constructor Section(String title, Question question)

    /** Constructor with question stores the title. */
    @Test
    public void testConstructorWithQuestion_titleIsSet() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("Intro", q);
        assertEquals("Intro", s.getTitle());
    }

    /** Constructor with question stores the question reference. */
    @Test
    public void testConstructorWithQuestion_questionIsSet() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("Intro", q);
        assertSame(q, s.getQuestion());
    }

    /** Constructor with question starts with an empty solutions list. */
    @Test
    public void testConstructorWithQuestion_solutionsStartEmpty() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("Intro", q);
        assertNotNull(s.getSolutions());
        assertTrue(s.getSolutions().isEmpty());
    }

    /** Constructor with question starts with empty content. */
    @Test
    public void testConstructorWithQuestion_contentStartsEmpty() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("Intro", q);
        assertEquals("", s.getContent());
    }

    // Constructor Section(String title, ArrayList<Solution> solutions)

    /** Constructor with solutions stores the title. */
    @Test
    public void testConstructorWithSolutions_titleIsSet() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        ArrayList<Solution> solutions = new ArrayList<>();
        solutions.add(makeSolution(q, p, "Solution one", 5));

        Section s = new Section("Solutions", solutions);
        assertEquals("Solutions", s.getTitle());
    }

    /** Constructor with solutions stores the solutions list contents. */
    @Test
    public void testConstructorWithSolutions_solutionsAreSet() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        ArrayList<Solution> solutions = new ArrayList<>();
        solutions.add(makeSolution(q, p, "Solution one", 5));
        solutions.add(makeSolution(q, p, "Solution two", 10));

        Section s = new Section("Solutions", solutions);
        assertEquals(2, s.getSolutions().size());
    }

    /** Constructor with solutions starts with empty content. */
    @Test
    public void testConstructorWithSolutions_contentStartsEmpty() {
        ArrayList<Solution> solutions = new ArrayList<>();
        Section s = new Section("Solutions", solutions);
        assertEquals("", s.getContent());
    }

    // Constructor Section(String title, String content)

    /** Constructor with content stores the title. */
    @Test
    public void testConstructorWithContent_titleIsSet() {
        Section s = new Section("Overview", "This section covers...");
        assertEquals("Overview", s.getTitle());
    }

    /** Constructor with content stores the content. */
    @Test
    public void testConstructorWithContent_contentIsSet() {
        Section s = new Section("Overview", "This section covers...");
        assertEquals("This section covers...", s.getContent());
    }

    /** Constructor with content starts with an empty solutions list. */
    @Test
    public void testConstructorWithContent_solutionsStartEmpty() {
        Section s = new Section("Overview", "some content");
        assertNotNull(s.getSolutions());
        assertTrue(s.getSolutions().isEmpty());
    }

    // addSolution()

    /** Adding one solution increases the list size to 1. */
    @Test
    public void testAddSolution_increasesSizeByOne() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol = makeSolution(q, p, "Solution one", 5);

        Section s = new Section("Solutions", q);
        s.addSolution(sol);
        assertEquals(1, s.getSolutions().size());
    }

    /** Added solution should be present in the list. */
    @Test
    public void testAddSolution_solutionIsPresent() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol = makeSolution(q, p, "Solution one", 5);

        Section s = new Section("Solutions", q);
        s.addSolution(sol);
        assertTrue(s.getSolutions().contains(sol));
    }

    /** Adding two different solutions stores both. */
    @Test
    public void testAddSolution_multipleSolutions() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol1 = makeSolution(q, p, "Solution one", 5);
        Solution sol2 = makeSolution(q, p, "Solution two", 10);

        Section s = new Section("Solutions", q);
        s.addSolution(sol1);
        s.addSolution(sol2);
        assertEquals(2, s.getSolutions().size());
    }

    /** Adding the same solution twice does not duplicate it. */
    @Test
    public void testAddSolution_duplicateIgnored() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol = makeSolution(q, p, "Solution one", 5);

        Section s = new Section("Solutions", q);
        s.addSolution(sol);
        s.addSolution(sol);
        assertEquals(1, s.getSolutions().size());
    }

    /** Adding null leaves the solutions list unchanged. */
    @Test
    public void testAddSolution_nullIgnored() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("Solutions", q);
        s.addSolution(null);
        assertTrue(s.getSolutions().isEmpty());
    }

    // removeSolution()

    /** Removing one of two solutions decreases the size by one. */
    @Test
    public void testRemoveSolution_decreasesSizeByOne() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol1 = makeSolution(q, p, "Solution one", 5);
        Solution sol2 = makeSolution(q, p, "Solution two", 10);

        Section s = new Section("Solutions", q);
        s.addSolution(sol1);
        s.addSolution(sol2);
        s.removeSolution(sol1);
        assertEquals(1, s.getSolutions().size());
    }

    /** Removed solution should no longer be present. */
    @Test
    public void testRemoveSolution_solutionIsAbsent() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol = makeSolution(q, p, "Solution one", 5);

        Section s = new Section("Solutions", q);
        s.addSolution(sol);
        s.removeSolution(sol);
        assertFalse(s.getSolutions().contains(sol));
    }

    /** Removing a solution not in the list keeps the section empty. */
    @Test
    public void testRemoveSolution_notPresent_doesNothing() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol = makeSolution(q, p, "Solution one", 5);

        Section s = new Section("Solutions", q);
        s.removeSolution(sol);
        assertTrue(s.getSolutions().isEmpty());
    }

    /** Removing one solution should not remove the other one. */
    @Test
    public void testRemoveSolution_onlyRemovesTargetSolution() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol1 = makeSolution(q, p, "Solution one", 5);
        Solution sol2 = makeSolution(q, p, "Solution two", 10);

        Section s = new Section("Solutions", q);
        s.addSolution(sol1);
        s.addSolution(sol2);
        s.removeSolution(sol1);
        assertTrue(s.getSolutions().contains(sol2));
    }

    // toString()

    /** toString should include the section title. */
    @Test
    public void testToString_containsTitle() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("My Section", q);
        assertTrue(s.toString().contains("My Section"));
    }

    /** toString should include the number of stored solutions. */
    @Test
    public void testToString_containsSolutionCount() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution sol1 = makeSolution(q, p, "Solution one", 5);
        Solution sol2 = makeSolution(q, p, "Solution two", 10);

        Section s = new Section("My Section", q);
        s.addSolution(sol1);
        s.addSolution(sol2);
        assertTrue(s.toString().contains("2"));
    }

    /** Empty section should show zero solutions in toString. */
    @Test
    public void testToString_emptySectionShowsZero() {
        Question q = makeQuestion("q-001", "Binary Search");
        Section s = new Section("Empty", q);
        assertTrue(s.toString().contains("0"));
    }
}