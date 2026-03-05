package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

/**
 * 
 * @author Dawson Prewett
 * @author Hayden Gregoire
 * @author Jordan Chen
 */

public class Solution {
    private final Question question;
    private final User author;
    private String content;
    private String codeFile;
    private String imagePath;
    private final LocalDate submittedAt;
    private int timeSpent;
    private final ArrayList<Comment> comments;
    private int upvotes;
    private int downvotes;
    
    public Solution(Question question, User author, String content,
                    String codeFile, String imagePath, LocalDate submittedAt,
                    int timeSpent, ArrayList<Comment> comments, int upvotes, int downvotes) {
        this.question = question;
        this.author = author;
        this.content = content;
        this.codeFile = codeFile;
        this.imagePath = imagePath;
        this.submittedAt = submittedAt;
        this.timeSpent = timeSpent;
        this.comments = comments;
        this.upvotes = upvotes;
        this.downvotes = downvotes;
    }

    // Constructor for new submissions
    public Solution(Question question, User author, String content,
                    String codeFile, String imagePath, int timeSpent) {
        this.question = question;
        this.author = author;
        this.content = content;
        this.codeFile = codeFile;
        this.imagePath = imagePath;
        this.submittedAt = LocalDate.now();
        this.timeSpent = timeSpent;
        this.comments = new ArrayList<>();
        this.upvotes = 0;
        this.downvotes = 0;
    }

    public Solution(String solutionId, UUID authorId, String authorUsername, String content,
                String codeFile, String imagePath, LocalDate submittedAt,
                int timeSpent, int upvotes, int downvotes) {
    this.solutionId = solutionId;
    this.content = content;
    this.codeFile = codeFile;
    this.imagePath = imagePath;
    this.submittedAt = submittedAt;
    this.timeSpent = timeSpent;
    this.upvotes = upvotes;
    this.downvotes = downvotes;
    this.comments = new ArrayList<>();
    this.question = null;
    this.author = null;
    }

    public void addComment(Comment comment) {
        if (comment == null) return;
        comments.add(comment);
    }

    public void removeComment(Comment comment) {
        comments.remove(comment);
    }

    public void upvote() {
        upvotes++;
    }

    public void downvote() {
        downvotes++;
    }

    public int getVoteScore() {
        return upvotes - downvotes;
    }

    public Question getQuestion() {
        return question;
    }

    public String getContent() {
        return content;
    }

    public String getCodeFile() {
        return codeFile;
    }

    public String getImagePath() {
        return imagePath;
    }

    public LocalDate getSubmittedAt() {
        return submittedAt;
    }

    public int getTimeSpent() {
        return timeSpent;
    }

    public int getUpvotes() {
        return upvotes;
    }

    public int getDownvotes() {
        return downvotes;
    }

    public ArrayList<Comment> getComments() {
        return new ArrayList<>(comments);
    }

    public User getAuthor() {
        return author;
    }

    @Override
    public String toString() {
        return "Solution{" +
                "question=" + question +
                ", author=" + author +
                ", submittedAt=" + submittedAt +
                ", timeSpent=" + timeSpent +
                ", voteScore=" + getVoteScore() +
                ", comments=" + comments.size() +
                '}';
    }
}
