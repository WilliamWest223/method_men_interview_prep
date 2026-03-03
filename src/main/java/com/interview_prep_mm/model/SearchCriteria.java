package com.interview_prep_mm.model;

import java.util.ArrayList;

/**
 * @author Phoenix Toon
 */
public class SearchCriteria {

    private String keyword;
    private ArrayList<Topic> topics;
    private Course course;
    private Difficulty difficulty;

    public SearchCriteria() {}

    public SearchCriteria(String keyword, ArrayList<Topic> topics, Course course, Difficulty difficulty) {
        this.keyword = keyword;
        this.topics = topics;
        this.course = course;
        this.difficulty = difficulty;
    }
    
    public String getKeyword() { 
        return keyword; 
    }
    public void setKeyword(String keyword) { 
        this.keyword = keyword; 
    }
    public ArrayList<Topic> getTopics() { 
        return topics; 
    }
    public void setTopics(ArrayList<Topic> topics) { 
        this.topics = topics; 
    }
    public Course getCourse() { 
        return course; 
    }
    public void setCourse(Course course) { 
        this.course = course; 
    }
    public Difficulty getDifficulty() { 
        return difficulty; 
    }
    public void setDifficulty(Difficulty difficulty) { 
        this.difficulty = difficulty; 
    }
}
