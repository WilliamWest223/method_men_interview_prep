package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * 
 * @Author Dawson Prewett
 */

public class Comment {
    private UUID commentId;
    private User author;
    private String content;
    private LocalDate createdAt;
    private int upvotes;
    private int downvotes;

    public Comment(UUID commentId, Contributor author, String content,
                   LocalDate createdAt, int upvotes, int downvotes) {
        this.commentId = commentId;
        this.author = author;
        this.content = content;
        this.createdAt = createdAt;
        this.upvotes = upvotes;
        this.downvotes = downvotes;
    }

    //TODO addComment and removeComment Methods, not featured on UML.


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
        return "Comment{" +
                "commentId=" + commentId +
                ", author=" + author.getUsername() +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                ", score=" + getVoteScore() +
                '}';
    }
}
