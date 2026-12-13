package com.interview_prep_mm.model;

import java.util.ArrayList;

/**
 * Section
 *
 * @author Will West
 */
public class Section {

    private String title;
    private Question question;
    private String content;
    private ArrayList<Solution> solutions;

    public Section(String title, Question question) {
        this.title = title;
        this.question = question;
        this.solutions = new ArrayList<>();
        this.content = "";
    }

    public Section(String title, ArrayList<Solution> solutions) {
        this.title = title;
        this.solutions = solutions;
        this.content = "";
    }

    public Section(String title, String content) {
        this.title = title;
        this.content = content;
        this.solutions = new ArrayList<>();
    }

    public void addSolution(Solution solution) {
        if (solution == null) {
            return;
        }
        if (solutions == null) {
            solutions = new ArrayList<>();
        }
        if (!solutions.contains(solution)) {
            solutions.add(solution);
        }
    }

    public void removeSolution(Solution solution) {
        if (solutions != null) {
            solutions.remove(solution);
        }
    }

    @Override
    public String toString() {
        return "Section{title='" + title + "', solutions=" + (solutions != null ? solutions.size() : 0) + "}";
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public ArrayList<Solution> getSolutions() {
        return solutions;
    }

    public void setSolutions(ArrayList<Solution> solutions) {
        this.solutions = solutions;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
