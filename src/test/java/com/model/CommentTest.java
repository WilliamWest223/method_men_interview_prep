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

/*
 * @author Dawson Prewett
 * +--------------------------------+-------------------------------------------------------------------------+
 * | Test                           | Reasoning                                                               |
 * +--------------------------------+-------------------------------------------------------------------------+
 * | makePlayer                     | Creates a temp player for to run the comments on. nnnnnnn               |
 * | nullReply_listRemainsEmpty     | If a null value is added, check to see if the list remains as empty.    |
 * | replyNotInList_listStaysEmpty  | If a reply is not in the list, the list stays empty.                    |
 * | twoReplies_sizeIsTwo           | Adding two replies to a comment stores them in the same list            |
 * | existingReply_isAbsentFromList | Check to see if the existing reply is absent from list.                 |
 * | replyNotInList_listStaysEmpty  | Removing a reply from a list that was never there keeps the list empty. |
 * | RemoveReply_onlyTarget         | If a reply is removed, make sure it is just the one that was targeted.  |
 * | newVote_downvoteCountUnchanged | If upvote is chosen does not change the down vote count.                |
 * | newVote_upvoteCountUnchanged   | If downvote is chosen does not change the up vote count.                |
 * | twoUsersVoteDifferently_status | User votes are indepedent to the user.                                  |
 * 
 * +--------------------------------+-------------------------------------------------------------------------+
 */








/**
 * Comment testing class.
 * 
 * 
 * Covers: constructor, addReply(), removeReply(), upvote(), downvote(),
 *  getVoteScore(), getVoteStatus(), and toString()
 * 
 * 
 */

public class CommentTest 
{
        
 
    
    private Player makePlayer(String id, String username) {
        return new Player(
                id, username, String.valueOf("pass".hashCode()),
                username + "@test.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }
 
   
    private Comment makeComment(Player author, String content) {
        return new Comment(author, content, LocalDate.now(), 0, 0);
    }
 
    
 
    @Test
    public void repliesListIsInitializedEmpty() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Hello");
        assertNotNull(c.getReplies());
        assertTrue(c.getReplies().isEmpty());
    }
 
  
    @Test
    public void oneReply_sizeIsOne() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply = makeComment(p, "Reply");
        parent.addReply(reply);
        assertEquals(1, parent.getReplies().size());
    }
 
    @Test
    public void replyIsPresentInList() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply = makeComment(p, "Reply");
        parent.addReply(reply);
        assertTrue(parent.getReplies().contains(reply));
    }
 
    
    @Test
    public void twoReplies_sizeIsTwo() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        parent.addReply(makeComment(p, "First reply"));
        parent.addReply(makeComment(p, "Second reply"));
        assertEquals(2, parent.getReplies().size());
    }
 
    
     
    @Test
    public void nullReply_listRemainsEmpty() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        parent.addReply(null);
        assertTrue(parent.getReplies().isEmpty());
    }
 
 
    @Test
    public void existingReply_decreasesSizeByOne() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply1 = makeComment(p, "First reply");
        Comment reply2 = makeComment(p, "Second reply");
        parent.addReply(reply1);
        parent.addReply(reply2);
        parent.removeReply(reply1);
        assertEquals(1, parent.getReplies().size());
    }
 
    
    @Test
    public void existingReply_isAbsentFromList() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply = makeComment(p, "Reply");
        parent.addReply(reply);
        parent.removeReply(reply);
        assertFalse(parent.getReplies().contains(reply));
    }
 
    @Test
    public void replyNotInList_listStaysEmpty() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment notAdded = makeComment(p, "Never added");
        parent.removeReply(notAdded);
        assertTrue(parent.getReplies().isEmpty());
    }
 
    @Test
    public void RemoveReply_onlyTarget() {
        Player p = makePlayer("p-001", "alice");
        Comment parent = makeComment(p, "Parent");
        Comment reply1 = makeComment(p, "First reply");
        Comment reply2 = makeComment(p, "Second reply");
        parent.addReply(reply1);
        parent.addReply(reply2);
        parent.removeReply(reply1);
        assertTrue(parent.getReplies().contains(reply2));
    }
 
   
    @Test
    public void upvoteCountIncrementsByOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        assertEquals(1, c.getUpvotes());
    }
 
    
    @Test
    public void downvoteCountUnchanged() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        assertEquals(0, c.getDownvotes());
    }
 
    
    @Test
    public void UserUpvotesTwice_countRemainsOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        c.upvote(voter);
        assertEquals(1, c.getUpvotes());
    }
 

    @Test
    public void switchFromDownvote_downvoteCountDecremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        c.upvote(voter);
        assertEquals(0, c.getDownvotes());
    }
 
    
    @Test
    public void switchFromDownvote_upvoteCountIncremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        c.upvote(voter);
        assertEquals(1, c.getUpvotes());
    }
 
  
    @Test
    public void voteStatusSetToOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        assertEquals(1, c.getVoteStatus(voter));
    }
 
   
    @Test
    public void testDownvote_newVote_downvoteCountIncrementsByOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        assertEquals(1, c.getDownvotes());
    }
 
    
    @Test
    public void newVote_upvoteCountUnchanged() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        assertEquals(0, c.getUpvotes());
    }
 
    
    @Test
    public void sameUserDownvotesTwice_countRemainsOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        c.downvote(voter);
        assertEquals(1, c.getDownvotes());
    }
 
   
    @Test
    public void switchFromUpvote_upvoteCountDecremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        c.downvote(voter);
        assertEquals(0, c.getUpvotes());
    }
 
    
    @Test
    public void switchFromUpvote_downvoteCountIncremented() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.upvote(voter);
        c.downvote(voter);
        assertEquals(1, c.getDownvotes());
    }
 

    @Test
    public void voteStatusSetToNegativeOne() {
        Player author = makePlayer("p-001", "alice");
        Player voter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        c.downvote(voter);
        assertEquals(-1, c.getVoteStatus(voter));
    }
 
    
    @Test
    public void moreUpvotes_returnsPositiveScore() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 7, 3);
        assertEquals(4, c.getVoteScore());
    }
 
    
    @Test
    public void Score_equalVotes_returnsZero() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 4, 4);
        assertEquals(0, c.getVoteScore());
    }
 
    
    @Test
    public void moreDownvotes_returnsNegativeScore() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 1, 5);
        assertEquals(-4, c.getVoteScore());
    }
 
    @Test
    public void noVotes_returnsZero() {
        Player author = makePlayer("p-001", "alice");
        Comment c = makeComment(author, "Hello");
        assertEquals(0, c.getVoteScore());
    }
 
    
    @Test
    public void userHasNotVoted_returnsZero() {
        Player author    = makePlayer("p-001", "alice");
        Player nonVoter  = makePlayer("p-002", "bob");
        Comment c = makeComment(author, "Hello");
        assertEquals(0, c.getVoteStatus(nonVoter));
    }
 
    @Test
    public void twoUsersVoteDifferently_statusesAreIndependent() {
        Player author    = makePlayer("p-001", "alice");
        Player upvoter   = makePlayer("p-002", "bob");
        Player downvoter = makePlayer("p-003", "carol");
        Comment c = makeComment(author, "Hello");
        c.upvote(upvoter);
        c.downvote(downvoter);
        assertEquals(1,  c.getVoteStatus(upvoter));
        assertEquals(-1, c.getVoteStatus(downvoter));
    }
 

    @Test
    public void containsAuthorUsername() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Hello");
        assertTrue(c.toString().contains("alice"));
    }
 
    
    @Test
    public void containsContent() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Unique content string");
        assertTrue(c.toString().contains("Unique content string"));
    }
 
    @Test
    public void positiveScore_containsCorrectScore() {
        Player author = makePlayer("p-001", "alice");
        Comment c = new Comment(author, "Hello", LocalDate.now(), 5, 2);
        assertTrue(c.toString().contains("score=3"));
    }
 
    @Test
    public void noVotes_containsScoreZero() {
        Player p = makePlayer("p-001", "alice");
        Comment c = makeComment(p, "Hello");
        assertTrue(c.toString().contains("score=0"));
    }

}
