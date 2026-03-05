package com.interview_prep_mm.model;

/**
 * @author Hayden Gregoire
 */
public interface Votable {
    void upvote();
    void downvote();
    int getUpvotes();
    int getDownvotes();
    int getVoteScore();
}
