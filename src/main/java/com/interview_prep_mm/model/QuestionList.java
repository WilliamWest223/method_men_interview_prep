package com.interview_prep_mm.model;
import java.util.ArrayList;
import java.util.Random;
/**
 * @author Phoenix Toon
 * @author Dawson Prewett
 */
public class QuestionList {

    Random random = new Random();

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
         if (question != null && !questions.contains(question)) {
            questions.add(question);
        }
    }

    public void removeQuestion(Question question) {
        questions.remove(question);
    }

    public void updateQuestion(Question question) {
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getQuestionId().equals(question.getQuestionId())) {
                questions.set(i, question);
                return;
            }
        }
    }

    public Question findQuestionByName(String name) {
        if (name == null) return null;
        for (Question q : questions) {
            if (name.equalsIgnoreCase(q.getName())) {
                return q;
            }
        }
        return null;
    }

    public ArrayList<Question> searchQuestions(String keyword, ArrayList<Topic> topics,
                                               Course course, Difficulty difficulty) {
        return new ArrayList<>();
    }

    public ArrayList<Question> getQuestionsByAuthor(Contributor author) {
        ArrayList<Question> results = new ArrayList<>();
        if (author == null) return results;
        for (Question q : questions) {
            if (author.equals(q.getAuthor())) {
                results.add(q);
            }
        }
        return results;
    }

    public ArrayList<Question> getQuestionsByDifficulty(Difficulty difficulty) {
         ArrayList<Question> results = new ArrayList<>();
        if (difficulty == null) return results;
        for (Question q : questions) {
            if (difficulty.equals(q.getDifficulty())) {
                results.add(q);
            }
        }
        return results;
    }

    public ArrayList<Question> getQuestionsByCourse(Course course) {
        ArrayList<Question> results = new ArrayList<>();
        if (course == null) return results;
        for (Question q : questions) {
            if (course.equals(q.getCourse())) {
                results.add(q);
            }
        }
        return results;
    }

    public ArrayList<Question> getQuestionsByTopic(Topic topic) {
       ArrayList<Question> results = new ArrayList<>();
        if (topic == null) return results;
        for (Question q : questions) {
            if (q.getTopics() != null && q.getTopics().contains(topic)) {
                results.add(q);
            }
        }
        return results;
    }

    public Question getDailyQuestion() {
         if (questions.isEmpty()) return null;
        return questions.get(random.nextInt(questions.size()));
        
    }

    public void saveQuestions() {
        DataWriter.saveQuestions(questions);
    }
}