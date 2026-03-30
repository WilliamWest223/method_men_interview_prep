package com.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import com.interview_prep_mm.model.Topic;


/*
 *  @author Dawson Prewett
 * +--------------------------------+-------------------------------------------------------------------------+
 * | Test                           | Reasoning                                                               |
 * +--------------------------------+-------------------------------------------------------------------------+
 * | makePlayer                     | Builds a temp player to store question and solution.                    |
 * | testAddTag_twoTags_sizeIsTwo   | Adding two files declares them seperately.                              |
 * | RmvTag_NotInList_listUnchanged | Removing a tag not in list does not do anything.                        |
 * | duplicateTopic_notAdded        | Duplicate topics not added.                                             |
 * | duplicateSolution_notAdded     | duplicate solutions not added.                                          |
 * | solutionNotInList_listUnchanged| Removing a solution not in the list leaves the list unchanged.          |
 * | existingComment_AbsentFromList | Removing a comment not in the list leaves the list unchanged.           |
 * | IsDailyQuestion_defaultIsFalse | Newly created question is not daily question by default.                |
 * | MarkAsDailyQuestion_flagIsTrue | markAsDailyQuestion sets the flag to true.                              |
 * | UnmarkDailyQuestion_flagIsFalse| unmarkAsDailyQuestion sets the flag back to false.                      |
 * | testContains_case_returnsTrue  | Case sensitivity is not an issue.                                       |
 * | testContains_null_returnsFalse | Case returns false when keyword  contains null.                         |
 * | TestRmvwrongPath_PathUnchanged | Removes path when the correct path is added.                            |
 * | testRmv_wrongPath_PathUnchanged|  removeImage does not clear the path when a different path is given.    | 
 * +--------------------------------+-------------------------------------------------------------------------+
 */


/**
 * QuestionTest Class
 * 
 * 
 */



public class QuestionTest {

    
    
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
                question, author, "Some solution content", null, null,
                LocalDate.now(), 5, new ArrayList<>(), 0, 0);
    }

    
    @Test
    public void testAddTag_tagIsPresentInList() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addTag("arrays");
        assertTrue(q.getTags().contains("arrays"));
    }

    
    @Test
    public void testAddTag_twoTags_sizeIsTwo() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addTag("arrays");
        q.addTag("sorting");
        assertEquals(2, q.getTags().size());
    }

    
    @Test
    public void testRemoveTag_existingTag_isAbsentFromList() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addTag("arrays");
        q.removeTag("arrays");
        assertFalse(q.getTags().contains("arrays"));
    }


    @Test
    public void RmvNotInList_listUnchanged() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addTag("arrays");
        q.removeTag("sorting");
        assertEquals(1, q.getTags().size());
    }

   
    @Test
    public void testAddHint_hintIsPresentInList() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addHint("Think divide and conquer");
        assertTrue(q.getHints().contains("Think divide and conquer"));
    }

    
        @Test
    public void testAddTopic_topicIsPresentInList() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addTopic(Topic.SEARCHING);
        assertTrue(q.getTopics().contains(Topic.SEARCHING));
    }

    
        @Test
    public void duplicateTopic_notAdded() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addTopic(Topic.SEARCHING);
        q.addTopic(Topic.SEARCHING);
        assertEquals(1, q.getTopics().size());
    }

    
    @Test
    public void duplicateSolution_notAdded() {
        Question q = makeQuestion("q-001", "Binary Search");
        Solution sol = makeSolution(q, makePlayer("p-001", "alice"));
        q.addSolution(sol);
        q.addSolution(sol);
        assertEquals(1, q.getSolutions().size());
    }

    
    @Test
    public void testRemoveSolution_existingSolution_isAbsentFromList() {
        Question q = makeQuestion("q-001", "Binary Search");
        Solution sol = makeSolution(q, makePlayer("p-001", "alice"));
        q.addSolution(sol);
        q.removeSolution(sol);
        assertFalse(q.getSolutions().contains(sol));
    }

   
    @Test
    public void solutionNotInList_listUnchanged() {
        Question q = makeQuestion("q-001", "Binary Search");
        Solution sol = makeSolution(q, makePlayer("p-001", "alice"));
        q.removeSolution(sol);
        assertTrue(q.getSolutions().isEmpty());
    }

    
    @Test
    public void testAddComment_duplicateComment_notAdded() {
        Question q = makeQuestion("q-001", "Binary Search");
        Comment c = new Comment(makePlayer("p-001", "alice"), "Nice!", LocalDate.now(), 0, 0);
        q.addComment(c);
        q.addComment(c);
        assertEquals(1, q.getComments().size());
    }

    
    @Test
    public void existingComment_AbsentFromList() {
        Question q = makeQuestion("q-001", "Binary Search");
        Comment c = new Comment(makePlayer("p-001", "alice"), "Nice!", LocalDate.now(), 0, 0);
        q.addComment(c);
        q.removeComment(c);
        assertFalse(q.getComments().contains(c));
    }

    
    @Test
    public void IsDailyQuestion_defaultIsFalse() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertFalse(q.isDailyQuestion());
    }

    
    @Test
    public void MarkAsDailyQuestion_flagIsTrue() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.markAsDailyQuestion();
        assertTrue(q.isDailyQuestion());
    }

    @Test
    public void UnmarkDailyQuestion_flagIsFalse() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.markAsDailyQuestion();
        q.unmarkAsDailyQuestion();
        assertFalse(q.isDailyQuestion());
    }

    
    @Test
    public void testContains_keywordMatchesName_returnsTrue() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertTrue(q.contains("Binary"));
    }

    
    @Test
    public void testContains_keywordMatchesDescription_returnsTrue() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertTrue(q.contains("test description"));
    }

    
    @Test
    public void testContains_case_returnsTrue() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertTrue(q.contains("binary search"));
    }

  
    @Test
    public void testContains_keywordNotPresent_returnsFalse() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertFalse(q.contains("linked list"));
    }

    
    @Test
    public void testContains_null_returnsFalse() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertFalse(q.contains(null));
    }

    
    @Test
    public void testAddImage_imagePathIsSet() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addImage("/images/binarysearch.png");
        assertEquals("/images/binarysearch.png", q.getImagePath());
    }

    
    @Test
    public void testRmv_imagePathIsNull() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addImage("/images/binarysearch.png");
        q.removeImage("/images/binarysearch.png");
        assertNull(q.getImagePath());
    }

    /** removeImage does not clear the path when a different path is given. */
    @Test
    public void testRmv_wrongPath_PathUnchanged() {
        Question q = makeQuestion("q-001", "Binary Search");
        q.addImage("/images/binarysearch.png");
        q.removeImage("/images/other.png");
        assertEquals("/images/binarysearch.png", q.getImagePath());
    }

    
    @Test
    public void testToString_containsName() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertTrue(q.toString().contains("Binary Search"));
    }

    
    @Test
    public void testToString_containsVoteScoreZero() {
        Question q = makeQuestion("q-001", "Binary Search");
        assertTrue(q.toString().contains("voteScore=0"));
    }
}
