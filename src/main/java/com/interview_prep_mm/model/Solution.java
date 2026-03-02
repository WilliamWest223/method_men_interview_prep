package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * 
 * @Author Dawson Prewett
 */

public class Solution
{
    private Question question;
    private User author;
    private String content;
    private String codeFile;
    private String imagePath;
    private LocalDate submittedAt;
    private int timeSpent;
    private ArrayList<Comment> comments;
    private int upvotes;
    private int downvotes;

    
    public Solution(Question question, Contributor author, String content,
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
    public Solution(Question question, Contributor author, String content,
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

    public void addComment(Comment comment) {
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

    @Override
    public String toString() {
        return "Solution{" +
                "question=" + question.getName() +
                ", author=" + author.getUsername() +
                ", content='" + content + '\'' +
                ", submittedAt=" + submittedAt +
                ", timeSpent=" + timeSpent +
                ", score=" + getVoteScore() +
                '}';
    }  

}
