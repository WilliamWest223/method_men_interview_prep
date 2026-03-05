package com.interview_prep_mm.model;

/**
 * @author Hayden Gregoire
 */
public interface Votable {
    void upvote(User user);
    void downvote(User user);
    int getUpvotes();
    int getDownvotes();
    int getVoteScore();
    int getVoteStatus(User user);
}
