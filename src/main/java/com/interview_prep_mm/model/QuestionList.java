package com.interview_prep_mm.model;
import java.util.ArrayList;
/**
 * @author Phoenix Toon
 */
public class QuestionList {

    private static QuestionList instance;
    
    private ArrayList<Question> questions;

    private QuestionList() {
        questions = DataLoader.getQuestions();
    }

    public static QuestionList getInstance() {
        if (instance == null) {
            instance = new QuestionList();
        }
        return instance;
    }
    
    public ArrayList<Question> getQuestions() {
        return questions;
    }

    public void addQuestion(Question question) {

    }

    public void removeQuestion(Question question) {

    }

    public void updateQuestion(Question question) {

    }

    public Question findQuestionByName(String name) {
        return null;
    }

    public ArrayList<Question> searchQuestions(String keyword, ArrayList<Topic> topics,
                                               Course course, Difficulty difficulty) {
        return null;
    }

    public ArrayList<Question> getQuestionsByAuthor(Contributor author) {
        return null;
    }

    public ArrayList<Question> getQuestionsByDifficulty(Difficulty difficulty) {
        return null;
    }

    public ArrayList<Question> getQuestionsByCourse(Course course) {
        return null;
    }

    public ArrayList<Question> getQuestionsByTopic(Topic topic) {
        return null;
    }

    public Question getDailyQuestion() {
        return null;
    }

    public void saveQuestions() {
        DataWriter.saveQuestions(questions);
    }
}