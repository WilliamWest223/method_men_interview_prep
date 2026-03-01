package com.interview_prep_mm.model;
import java.util.ArrayList;
/**
 * @author Phoenix Toon
 */
public class Facade {

    private User currentUser;

    private static Facade instance;

    private Facade() {}

    public static Facade getInstance() {
        if (instance == null) {
            instance = new Facade();
        }
        return instance;
    }

    public void initialize() {

    }

    public void shutdown() {

    }

    public void saveAll() {

    }

    public User login(String username, String password) {
        return null;
    }

    public void logout() {

    }

    public boolean isLoggedIn() {
        return false;
    }

    public User getCurrentUser() {
        return null;
    }

    public ArrayList<Question> getAllQuestions() {
        return null;
    }

    public Question getQuestion(Question question) {
        return null;
    }

    public Question getDailyQuestion() {
        return null;
    }

    public ArrayList<Question> searchQuestions(SearchCriteria criteria) {
        return null;
    }

    public ArrayList<Solution> getQuestionSolutions(Question question) {
        return null;
    }

    public ArrayList<Comment> getQuestionComments(Question question) {
        return null;
    }

    public ArrayList<Comment> getSolutionComments(Solution solution) {
        return null;
    }

    public Solution submitSolution(Question question, String content, String codeFilePath, String imagePath) {
        return null;
    }

    public boolean deleteSolution(Solution solution) {
        return false;
    }

    public Comment addCommentToQuestion(Question question, String content) {
        return null;
    }

    public Comment addCommentToSolution(Solution solution, String content) {
        return null;
    }

    public boolean deleteComment(Comment comment) {
        return false;
    }

    public void upvoteQuestion(Question question) {

    }

    public void downvoteQuestion(Question question) {

    }

    public void upvoteSolution(Solution solution) {

    }

    public void downvoteSolution(Solution solution) {

    }

    public void upvoteComment(Comment comment) {

    }

    public void downvoteComment(Comment comment) {

    }

    public void bookmarkQuestion(Question question) {

    }

    public void removeBookmark(Question question) {

    }

    public ArrayList<Question> getBookmarkedQuestions() {
        return null;
    }

    public Question createQuestion(String name, String description, QuestionType type,
                                   ArrayList<String> tags, ArrayList<String> hints,
                                   Difficulty difficulty, int goalTime,
                                   Course course, ArrayList<Topic> topics) {
        return null;
    }

    public boolean editQuestion(Question question, String name, String description,
                                ArrayList<String> tags, ArrayList<String> hints,
                                Difficulty difficulty, int goalTime,
                                Course course, ArrayList<Topic> topics) {
        return false;
    }

    public boolean deleteQuestion(Question question) {
        return false;
    }

    public void addImageToQuestion(Question question, String imagePath) {

    }

    public void removeImageFromQuestion(Question question, String imagePath) {

    }
}