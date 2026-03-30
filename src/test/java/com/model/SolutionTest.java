package com.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Comment;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;
import com.interview_prep_mm.model.Solution;


/*
 * @author Dawson Prewett
 * +--------------------------------+-------------------------------------------------------------------------+
 * | Test                             | Reasoning                                                               |
 * +--------------------------------+-------------------------------------------------------------------------+
 * | makePlayer                       | Creates a temp player for to run the comments on.                       |
 * | testConst_negativeTime_Illegal   | Constructor throws illegal exception when the time is negative.         |
 * | testConst_negUpvotes_Illegal     | Throws illegal exception when the upvotes are negative                  |
 * | testConst_negDownvotes_Illegal   | Throws illegal exception when the upvotes are negative                  |
 * | testConst_nullCont_defaultsEmpty | Constructor defaults to empty when the solution is null                 |
 * | testConst_null_defaultsToToday   | If the time is null at submission it defaults to the current time       |
 * | testConst_nullCom_defaultsToEmptyList | Null comments default to empty list.                               |
 * | testAddComment_nullComment_listRemainsEmpty | Adding a null comment does not expand the list size.         |
 * +--------------------------------+-------------------------------------------------------------------------+
 */

/**
 * Solution Test Class 
 * 
 */




public class SolutionTest {

    

    
    private Question makeQuestion(String id, String name) {
        return new Question(
                id, name, "A test description", QuestionType.FREE_RESPONSE,
                Difficulty.EASY, 10, Course.CSCE146, LocalDate.now(),
                0, 0, false, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    private Player makePlayer(String id, String username) {
        return new Player(
                id, username, String.valueOf("pass".hashCode()),
                username + "@test.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }

    private Solution makeSolution(Question question, Player author) {
        return new Solution(
                question, author, "Some content", null, null,
                LocalDate.now(), 5, new ArrayList<>(), 0, 0);
    }

    

    @Test
    public void testConst_negativeTime_Illegal() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        assertThrows(IllegalArgumentException.class, () ->
                new Solution(q, p, "content", null, null,
                        LocalDate.now(), -1, new ArrayList<>(), 0, 0));
    }

    
    @Test
    public void testConst_negUpvotes_Illegal() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        assertThrows(IllegalArgumentException.class, () ->
                new Solution(q, p, "content", null, null,
                        LocalDate.now(), 5, new ArrayList<>(), -1, 0));
    }

    
    @Test
    public void testConst_negDownvotes_Illegal() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        assertThrows(IllegalArgumentException.class, () ->
                new Solution(q, p, "content", null, null,
                        LocalDate.now(), 5, new ArrayList<>(), 0, -1));
    }

    
    @Test
    public void testConst_nullContent_defaultsEmpty() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution s = new Solution(q, p, null, null, null,
                LocalDate.now(), 5, new ArrayList<>(), 0, 0);
        assertEquals("", s.getContent());
    }

    
    @Test
    public void testConst_null_defaultsToToday() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution s = new Solution(q, p, "content", null, null,
                null, 5, new ArrayList<>(), 0, 0);
        assertEquals(LocalDate.now(), s.getSubmittedAt());
    }

    
    @Test
    public void testConst_nullCom_defaultsToEmptyList() {
        Question q = makeQuestion("q-001", "Binary Search");
        Player p = makePlayer("p-001", "alice");
        Solution s = new Solution(q, p, "content", null, null,
                LocalDate.now(), 5, null, 0, 0);
        assertNotNull(s.getComments());
        assertTrue(s.getComments().isEmpty());
    }


    @Test
    public void testAddComment_nullComment_listRemainsEmpty() {
        Solution s = makeSolution(makeQuestion("q-001", "Binary Search"), makePlayer("p-001", "alice"));
        s.addComment(null);
        assertTrue(s.getComments().isEmpty());
    }

    @Test
    public void testAddComment_commentIsPresentInList() {
        Player p = makePlayer("p-001", "alice");
        Solution s = makeSolution(makeQuestion("q-001", "Binary Search"), p);
        Comment c = new Comment(p, "Great!", LocalDate.now(), 0, 0);
        s.addComment(c);
        assertTrue(s.getComments().contains(c));
    }

    
    @Test
    public void testRemoveComment_existingComment_isAbsentFromList() {
        Player p = makePlayer("p-001", "alice");
        Solution s = makeSolution(makeQuestion("q-001", "Binary Search"), p);
        Comment c = new Comment(p, "Great!", LocalDate.now(), 0, 0);
        s.addComment(c);
        s.removeComment(c);
        assertFalse(s.getComments().contains(c));
    }

    
    @Test
    public void testRemoveComment_onlyTargetCommentIsRemoved() {
        Player p = makePlayer("p-001", "alice");
        Solution s = makeSolution(makeQuestion("q-001", "Binary Search"), p);
        Comment c1 = new Comment(p, "First", LocalDate.now(), 0, 0);
        Comment c2 = new Comment(p, "Second", LocalDate.now(), 0, 0);
        s.addComment(c1);
        s.addComment(c2);
        s.removeComment(c1);
        assertTrue(s.getComments().contains(c2));
    }

    
    @Test
    public void testToString_containsTimeSpent() {
        Player p = makePlayer("p-001", "alice");
        Solution s = new Solution(makeQuestion("q-001", "Binary Search"), p, "content",
                null, null, LocalDate.now(), 15, new ArrayList<>(), 0, 0);
        assertTrue(s.toString().contains("timeSpent=15"));
    }

   
    @Test
    public void testToString_containsCommentCount() {
        Player p = makePlayer("p-001", "alice");
        Solution s = makeSolution(makeQuestion("q-001", "Binary Search"), p);
        s.addComment(new Comment(p, "Nice!", LocalDate.now(), 0, 0));
        assertTrue(s.toString().contains("comments=1"));
    }
}