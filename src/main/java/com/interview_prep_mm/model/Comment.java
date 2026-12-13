package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 *
 * @author Dawson Prewett
 * @author Hayden Gregoire
 */
public class Comment implements Votable {

    private User author;
    private String content;
    private LocalDate createdAt;
    private int upvotes;
    private int downvotes;
    private ArrayList<Comment> replies;
    private HashMap<User, Integer> userVotes = new HashMap<>();

    public Comment(User author, String content,
            LocalDate createdAt, int upvotes, int downvotes) {
        this.author = author;
        this.content = content;
        this.createdAt = createdAt;
        this.upvotes = upvotes;
        this.downvotes = downvotes;
        this.replies = new ArrayList<>();
    }

    public void addReply(Comment reply) {
        if (reply == null) {
            return;
        }
        if (replies == null) {
            replies = new ArrayList<>();
        }
        replies.add(reply);
    }

    public void removeReply(Comment reply) {
        if (replies != null) {
            replies.remove(reply);
        }
    }

    @Override
    public void upvote(User user) {
        int status = getVoteStatus(user);
        if (status == 1) {
            return; // already upvoted

        }
        if (status == -1) {
            downvotes--; // switching from downvote

        }
        upvotes++;
        userVotes.put(user, 1);
    }

    @Override
    public void downvote(User user) {
        int status = getVoteStatus(user);
        if (status == -1) {
            return; // already downvoted

                }if (status == 1) {
            upvotes--; // switching from upvote

                }downvotes++;
        userVotes.put(user, -1);
    }

    @Override
    public int getUpvotes() {
        return upvotes;
    }

    @Override
    public int getDownvotes() {
        return downvotes;
    }

    @Override
    public int getVoteScore() {
        return upvotes - downvotes;
    }

    @Override
    public int getVoteStatus(User user) {
        return userVotes.getOrDefault(user, 0);
    }

    public User getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public ArrayList<Comment> getReplies() {
        return replies;
    }

    @Override
    public String toString() {
        return "Comment{"
                + ", author=" + (author != null ? author.getUsername() : "unknown")
                + ", content='" + content + '\''
                + ", createdAt=" + createdAt
                + ", score=" + getVoteScore()
                + '}';
    }
}
