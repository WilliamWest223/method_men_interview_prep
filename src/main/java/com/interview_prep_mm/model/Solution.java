package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 *
 * @author Dawson Prewett
 * @author Hayden Gregoire
 * @author Jordan Chen
 */
public class Solution implements Votable {

    private Question question;
    private User author;
    private String content;
    private String codeFile;
    private String imagePath;
    private final LocalDate submittedAt;
    private int timeSpent;
    private final ArrayList<Comment> comments;
    private int upvotes;
    private int downvotes;
    private HashMap<User, Integer> userVotes = new HashMap<>();

    public Solution(Question question, User author, String content, String codeFile, String imagePath, LocalDate submittedAt, int timeSpent, ArrayList<Comment> comments, int upvotes, int downvotes) {
        this.question = question; // may be null during loading
        this.author = author;
        this.content = (content == null) ? "" : content;
        this.codeFile = codeFile;
        this.imagePath = imagePath;
        this.submittedAt = (submittedAt == null) ? LocalDate.now() : submittedAt;

        if (timeSpent < 0) {
            throw new IllegalArgumentException("timeSpent cannot be negative");
        }
        this.timeSpent = timeSpent;

        this.comments = (comments == null) ? new ArrayList<>() : comments;

        if (upvotes < 0 || downvotes < 0) {
            throw new IllegalArgumentException("Votes cannot be negative");
        }
        this.upvotes = upvotes;
        this.downvotes = downvotes;
    }

    public Solution(Question question,
            User author,
            String content,
            String codeFile,
            String imagePath,
            int timeSpent) {

        this(question,
                author,
                content,
                codeFile,
                imagePath,
                LocalDate.now(),
                timeSpent,
                new ArrayList<>(),
                0,
                0);
    }

    public void addComment(Comment comment) {
        if (comment == null) {
            return;
        }
        comments.add(comment);
    }

    public void removeComment(Comment comment) {
        comments.remove(comment);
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

        }
        if (status == 1) {
            upvotes--; // switching from upvote

        }
        downvotes++;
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

    public ArrayList<Comment> getComments() {
        return new ArrayList<>(comments);
    }

    public User getAuthor() {
        return author;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    @Override
    public String toString() {
        return "Solution{"
                + "question=" + question
                + ", author=" + author
                + ", submittedAt=" + submittedAt
                + ", timeSpent=" + timeSpent
                + ", voteScore=" + getVoteScore()
                + ", comments=" + comments.size()
                + '}';
    }
}
