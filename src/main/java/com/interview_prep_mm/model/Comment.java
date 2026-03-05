package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * 
 * @Author Dawson Prewett
 */

public class Comment implements Votable{
    private User author;
    private String content;
    private LocalDate createdAt;
    private int upvotes;
    private int downvotes;
    private ArrayList<Comment> replies;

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
        if (replies == null) replies = new ArrayList<>();
        replies.add(reply);
    }

    public void removeReply(Comment reply) {
        if (replies != null) replies.remove(reply);
    }

    @Override
    public void upvote() {
        upvotes++;
    }

    @Override
    public void downvote() {
        downvotes++;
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
        return "Comment{" +
                ", author=" + author.getUsername() +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                ", score=" + getVoteScore() +
                '}';
    }
}
