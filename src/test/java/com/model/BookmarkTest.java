package com.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;

/**
 * @author Jordan Chen
 * Unit tests for bookmark behavior in {@link Player}/{@link com.interview_prep_mm.model.User}.
 * AI was used to help make this.
 * +--------------------------------------+----------------------------------------------+
 * | Test                                 | Reasoning                                    |
 * +--------------------------------------+----------------------------------------------+
 * | testAddBookmark_addsQuestionId       | Verifies bookmarking stores the question ID  |
 * |                                      | in the user's bookmark list.                 |
 * +--------------------------------------+----------------------------------------------+
 * | testAddBookmark_duplicateIgnored     | Verifies adding the same bookmark twice      |
 * |                                      | does not create a duplicate entry.           |
 * +--------------------------------------+----------------------------------------------+
 * | testRemoveBookmark_existingRemoved   | Verifies removing an existing bookmark       |
 * |                                      | actually deletes it from the list.           |
 * +--------------------------------------+----------------------------------------------+
 * | testRemoveBookmark_missingIgnored    | Verifies removing a bookmark that is not     |
 * |                                      | present leaves the bookmark list unchanged.  |
 * +--------------------------------------+----------------------------------------------+
 * | testBookmarkListStartsEmpty          | Verifies a new user begins with no saved     |
 * |                                      | bookmarks.                                   |
 * +--------------------------------------+----------------------------------------------+
 */
public class BookmarkTest {

    private Player player;
    private Question q1;
    private Question q2;

    @BeforeEach
    public void setUp() {
        player = new Player(
                "p-001", "alice", String.valueOf("alicepass".hashCode()),
                "alice@test.com", LocalDate.of(2000, 1, 1), AccountStatus.ACTIVE,
                LocalDate.now(), 0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());

        q1 = makeQuestion("q-001", "Binary Search");
        q2 = makeQuestion("q-002", "Linked List");
    }

    private Question makeQuestion(String id, String name) {
        return new Question(
                id, name, "desc", QuestionType.FREE_RESPONSE,
                Difficulty.EASY, 10, Course.CSCE146, LocalDate.now(),
                0, 0, false, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    @Test
    public void testAddBookmark_addsQuestionId() {
        player.addBookmark(q1);

        assertEquals(1, player.getBookmarkedQuestions().size());
        assertTrue(player.getBookmarkedQuestions().contains("q-001"));
    }

    @Test
    public void testAddBookmark_multipleDifferentBookmarks() {
        player.addBookmark(q1);
        player.addBookmark(q2);

        assertEquals(2, player.getBookmarkedQuestions().size());
        assertTrue(player.getBookmarkedQuestions().contains("q-001"));
        assertTrue(player.getBookmarkedQuestions().contains("q-002"));
    }

    @Test
    public void testAddBookmark_initializesListWhenNull() {
        player.setBookmarkedQuestions(null);

        player.addBookmark(q1);

        assertNotNull(player.getBookmarkedQuestions());
        assertEquals(1, player.getBookmarkedQuestions().size());
        assertTrue(player.getBookmarkedQuestions().contains("q-001"));
    }

    @Test
    public void testAddBookmark_duplicateIgnored() {
        player.addBookmark(q1);
        player.addBookmark(q1);

        assertEquals(1, player.getBookmarkedQuestions().size());
    }

    @Test
    public void testRemoveBookmark_removesExistingBookmark() {
        player.addBookmark(q1);
        player.addBookmark(q2);

        player.removeBookmark(q1);

        assertEquals(1, player.getBookmarkedQuestions().size());
        assertFalse(player.getBookmarkedQuestions().contains("q-001"));
        assertTrue(player.getBookmarkedQuestions().contains("q-002"));
    }

    @Test
    public void testRemoveBookmark_nonBookmarkedQuestionDoesNothing() {
        player.addBookmark(q1);

        player.removeBookmark(q2);

        assertEquals(1, player.getBookmarkedQuestions().size());
        assertTrue(player.getBookmarkedQuestions().contains("q-001"));
    }

    @Test
    public void testRemoveBookmark_nullListDoesNothing() {
        player.setBookmarkedQuestions(null);

        player.removeBookmark(q1);

        assertEquals(null, player.getBookmarkedQuestions());
    }
}
