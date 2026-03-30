package com.model;
 
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
 
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
 
import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Comment;
import com.interview_prep_mm.model.Player;

/**
 * Comment testing class.
 * 
 * @author Dawson Prewett 
 * 
 */

/**
 * 
 * 
+--------------------------------+-------------------------------------------------------------------+

| Test                                | Reasoning                                                                |

+--------------------------------+--------------------------------------------------------------------+

| empty user name       |     usernames need to be at least 6 characters  |

| duplicate user name  |     each username has to be unique                    |

| no "@"                          |     emails need to require an at sign                     |

| no "domain"                |     emails need a domain name                             |

+--------------------------------+--------------------------------------------------------------------+
 * 
 */



public class CommentTest 
{
        // Helpers
 
    /** Builds a minimal Player to use as a comment author or voter. */
    private Player makePlayer(String id, String username) {
        return new Player(
                id, username, String.valueOf("pass".hashCode()),
                username + "@test.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }
 
    /** Builds a minimal Comment with zero initial votes. */
    private Comment makeComment(Player author, String content) {
        return new Comment(author, content, LocalDate.now(), 0, 0);
    }
 
    // Constructor
 
    /** Constructor initializes replies to a non-null empty list. */
    @Test
    public void testConstructor_repliesListIsInitializedEmpty() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Hello");
        assertNotNull(c.getReplies());
        assertTrue(c.getReplies().isEmpty());
    }
 
    // addReply()
 
    /** Adding one reply increases the replies list size to 1. */
    @Test
    public void testAddReply_oneReply_sizeIsOne() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply = makeComment(p, "Reply");
        parent.addReply(reply);
        assertEquals(1, parent.getReplies().size());
    }
 
    /** Added reply object is present in the replies list. */
    @Test
    public void testAddReply_replyIsPresentInList() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply = makeComment(p, "Reply");
        parent.addReply(reply);
        assertTrue(parent.getReplies().contains(reply));
    }
 
    /** Adding two distinct replies stores both in the list. */
    @Test
    public void testAddReply_twoReplies_sizeIsTwo() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        parent.addReply(makeComment(p, "First reply"));
        parent.addReply(makeComment(p, "Second reply"));
        assertEquals(2, parent.getReplies().size());
    }
 
    /**
     * Adding null does not throw and the replies list remains empty.
     * NOTE: The current implementation calls replies.add(null) without a null
     * guard, which is a bug — null will be inserted into the list.
     * This test documents the expected safe behavior.
     */
    @Test
    public void testAddReply_nullReply_listRemainsEmpty() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        parent.addReply(null);
        assertTrue(parent.getReplies().isEmpty());
    }
 
    // removeReply()
 
    /** Removing an existing reply decreases the list size by one. */
    @Test
    public void testRemoveReply_existingReply_decreasesSizeByOne() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply1 = makeComment(p, "First reply");
        Comment reply2 = makeComment(p, "Second reply");
        parent.addReply(reply1);
        parent.addReply(reply2);
        parent.removeReply(reply1);
        assertEquals(1, parent.getReplies().size());
    }
 
    /** After removal, the removed reply is no longer in the list. */
    @Test
    public void testRemoveReply_existingReply_isAbsentFromList() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply = makeComment(p, "Reply");
        parent.addReply(reply);
        parent.removeReply(reply);
        assertFalse(parent.getReplies().contains(reply));
    }
 
    /** Removing a reply that was never added leaves the list unchanged. */
    @Test
    public void testRemoveReply_replyNotInList_listStaysEmpty() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment notAdded = makeComment(p, "Never added");
        parent.removeReply(notAdded);
        assertTrue(parent.getReplies().isEmpty());
    }
 
    /** Removing one reply does not remove the other reply in the list. */
    @Test
    public void testRemoveReply_onlyTargetReplyIsRemoved() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply1 = makeComment(p, "First reply");
        Comment reply2 = makeComment(p, "Second reply");
        parent.addReply(reply1);
        parent.addReply(reply2);
        parent.removeReply(reply1);
        assertTrue(parent.getReplies().contains(reply2));
    }
 
    // upvote()
 
    /** A first-time upvote increments the upvote count by exactly one. */
    @Test
    public void testUpvote_newVote_upvoteCountIncrementsByOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        assertEquals(1, c.getUpvotes());
    }
 
    /** A first-time upvote does not change the downvote count. */
    @Test
    public void testUpvote_newVote_downvoteCountUnchanged() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        assertEquals(0, c.getDownvotes());
    }
 
    /** Upvoting the same comment twice does not increment upvotes a second time. */
    @Test
    public void testUpvote_sameUserUpvotesTwice_countRemainsOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        c.upvote(voter);
        assertEquals(1, c.getUpvotes());
    }
 
    /** Switching from a downvote to an upvote decrements downvotes by one. */
    @Test
    public void testUpvote_switchFromDownvote_downvoteCountDecremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        c.upvote(voter);
        assertEquals(0, c.getDownvotes());
    }
 
    /** Switching from a downvote to an upvote increments upvotes by one. */
    @Test
    public void testUpvote_switchFromDownvote_upvoteCountIncremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        c.upvote(voter);
        assertEquals(1, c.getUpvotes());
    }
 
    /** After upvoting, getVoteStatus returns 1 for that user. */
    @Test
    public void testUpvote_voteStatusSetToOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        assertEquals(1, c.getVoteStatus(voter));
    }
 
    // downvote()
 
    /** A first-time downvote increments the downvote count by exactly one. */
    @Test
    public void testDownvote_newVote_downvoteCountIncrementsByOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        assertEquals(1, c.getDownvotes());
    }
 
    /** A first-time downvote does not change the upvote count. */
    @Test
    public void testDownvote_newVote_upvoteCountUnchanged() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        assertEquals(0, c.getUpvotes());
    }
 
    /** Downvoting the same comment twice does not increment downvotes a second time. */
    @Test
    public void testDownvote_sameUserDownvotesTwice_countRemainsOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        c.downvote(voter);
        assertEquals(1, c.getDownvotes());
    }
 
    /** Switching from an upvote to a downvote decrements upvotes by one. */
    @Test
    public void testDownvote_switchFromUpvote_upvoteCountDecremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        c.downvote(voter);
        assertEquals(0, c.getUpvotes());
    }
 
    /** Switching from an upvote to a downvote increments downvotes by one. */
    @Test
    public void testDownvote_switchFromUpvote_downvoteCountIncremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        c.downvote(voter);
        assertEquals(1, c.getDownvotes());
    }
 
    /** After downvoting, getVoteStatus returns -1 for that user. */
    @Test
    public void testDownvote_voteStatusSetToNegativeOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        assertEquals(-1, c.getVoteStatus(voter));
    }
 
    // getVoteScore()
 
    /** Vote score is upvotes minus downvotes when upvotes exceed downvotes. */
    @Test
    public void testGetVoteScore_moreUpvotes_returnsPositiveScore() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 7, 3);
        assertEquals(4, c.getVoteScore());
    }
 
    /** Vote score is zero when upvotes and downvotes are equal. */
    @Test
    public void testGetVoteScore_equalVotes_returnsZero() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 4, 4);
        assertEquals(0, c.getVoteScore());
    }
 
    /** Vote score is negative when downvotes exceed upvotes. */
    @Test
    public void testGetVoteScore_moreDownvotes_returnsNegativeScore() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 1, 5);
        assertEquals(-4, c.getVoteScore());
    }
 
    /** Vote score is zero on a brand-new comment with no votes cast. */
    @Test
    public void testGetVoteScore_noVotes_returnsZero() {
        Player author = makePlayer("p-001", "alice");
        Comment c = makeComment(author, "Hello");
        assertEquals(0, c.getVoteScore());
    }
 
    // getVoteStatus()
 
    /** A user who has never voted has a vote status of 0. */
    @Test
    public void testGetVoteStatus_userHasNotVoted_returnsZero() {
        Player author    = makePlayer("p-001", "alice");
        Player nonVoter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        assertEquals(0, c.getVoteStatus(nonVoter));
    }
 
    /** Two different users can each vote and have independent vote statuses. */
    @Test
    public void testGetVoteStatus_twoUsersVoteDifferently_statusesAreIndependent() {
        Player author    = makePlayer("p-001", "alice");
        Player upvoter   = makePlayer("p-002", "bob");
        Player downvoter = makePlayer("p-003", "carol");
        Comment c = makeComment(author, "Hello");
        c.upvote(upvoter);
        c.downvote(downvoter);
        assertEquals(1,  c.getVoteStatus(upvoter));
        assertEquals(-1, c.getVoteStatus(downvoter));
    }
 
    // toString()
 
    /** toString includes the author's username. */
    @Test
    public void testToString_containsAuthorUsername() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Hello");
        assertTrue(c.toString().contains("alice"));
    }
 
    /** toString includes the comment's content text. */
    @Test
    public void testToString_containsContent() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Unique content string");
        assertTrue(c.toString().contains("Unique content string"));
    }
 
    /** toString reflects a positive vote score with the correct label and value. */
    @Test
    public void testToString_positiveScore_containsCorrectScore() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 5, 2);
        assertTrue(c.toString().contains("score=3"));
    }
 
    /** toString reflects a zero vote score on a fresh comment. */
    @Test
    public void testToString_noVotes_containsScoreZero() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Hello");
        assertTrue(c.toString().contains("score=0"));
    }

}
