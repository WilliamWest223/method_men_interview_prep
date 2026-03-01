package com.interview_prep_mm.model;

import java.util.ArrayList;

/**
 * Section
 * @author Will West
 */
public class Section {

    private String title;
    private Question question;
    private ArrayList<Solution> solutions;

    public Section(String title, Question question) {
        this.title = title;
        this.question = question;
        this.solutions = new ArrayList<>();
    }

    public Section(String title, ArrayList<Solution> solutions) {
        this.title = title;
        this.solutions = solutions;
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public ArrayList<Solution> getSolutions() { return solutions; }
    public void setSolutions(ArrayList<Solution> solutions) { this.solutions = solutions; }
}
