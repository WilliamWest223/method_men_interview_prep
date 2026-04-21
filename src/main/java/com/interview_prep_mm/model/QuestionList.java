package com.interview_prep_mm.model;
import java.time.LocalDate;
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

    public void removeQuestion(Question question) 
    {
        questions.remove(question);
    }

    public void updateQuestion(Question question) 
    {
         if (question == null) return;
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

    public Question findQuestionById(String id) {
        if (id == null) return null;
        for (Question q : questions) {
            if (id.equals(q.getQuestionId())) {
                return q;
            }
        }
        return null;
    }

    /**
     * Questions created by this user: contributor {@code createdQuestions} ids when applicable,
     * otherwise {@link Question#getAuthor()} user id match.
     */
    public ArrayList<Question> getQuestionsCreatedByUser(User user) {
        if (user == null) {
            return new ArrayList<>();
        }
        ArrayList<Question> created = new ArrayList<>();
        if (user instanceof Contributor contributor) {
            if (contributor.getCreatedQuestions() != null) {
                for (String id : contributor.getCreatedQuestions()) {
                    Question q = findQuestionById(id);
                    if (q != null) {
                        created.add(q);
                    }
                }
            }
            return created;
        }
        for (Question q : questions) {
            if (q.getAuthor() != null && q.getAuthor().getUserId().equals(user.getUserId())) {
                created.add(q);
            }
        }
        return created;
    }

    public ArrayList<Question> searchQuestions(String keyword, ArrayList<Topic> topics,
                                               Course course, Difficulty difficulty) {
        ArrayList<Question> results = new ArrayList<>();
        for (Question q : questions) {
            boolean matchesKeyword    = keyword == null    || q.contains(keyword);
            boolean matchesCourse     = course == null     || course.equals(q.getCourse());
            boolean matchesDifficulty = difficulty == null || difficulty.equals(q.getDifficulty());
            boolean matchesTopics     = topics == null     || topics.isEmpty()
                                        || (q.getTopics() != null && q.getTopics().containsAll(topics));

            if (matchesKeyword && matchesCourse && matchesDifficulty && matchesTopics) {
                results.add(q);
            }
        }
        return results;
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
        Random seeded = new Random(LocalDate.now().toEpochDay());
        Question daily = questions.get(seeded.nextInt(questions.size()));
        for (Question q : questions) q.setDailyQuestion(false);
        daily.setDailyQuestion(true);
        return daily;
    }

    public void saveQuestions() {
        DataWriter.saveQuestions(questions);
    }
}