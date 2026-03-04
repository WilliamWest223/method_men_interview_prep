package com.interview_prep_mm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

/**
 * @author Phoenix Toon
 */
public class Facade {

    private User currentUser;
    private UserList userList;
    private QuestionList questionList;
    private static Facade instance;

    private Facade() {
    }

    public static Facade getInstance() {
        if (instance == null) {
            instance = new Facade();
        }
        return instance;
    }

    public void initialize() {
        userList = UserList.getInstance();
        questionList = QuestionList.getInstance();
    }

    public void shutdown() {
        saveAll();
        logout();
    }

    public void saveAll() {
        if (userList != null) {
            DataWriter.saveUsers(userList.getUsers());
        }
        /**
         * if (questionList != null) {
         * DataWriter.saveQuestions(questionList.getQuestions()); }
         */
    }

    public User login(String username, String password) {
        if (userList == null) {
            return null;
        }
        User user = userList.findUserByUsername(username);
        if (user != null && user.verifyPassword(password)) {
            currentUser = user;
            return user;
        }
        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public ArrayList<Question> getAllQuestions() {
        if (questionList == null) {
            return new ArrayList<>();
        }
        return questionList.getQuestions();
    }

    /**
     * public Question getQuestion(Question question) { if (questionList == null
     * || question == null) return null; return
     * questionList.findQuestionById(question.getQuestionId()); }
     */
    public Question getDailyQuestion() {
        if (questionList == null) {
            return null;
        }
        return questionList.getDailyQuestion();
    }

    public ArrayList<Question> searchQuestions(SearchCriteria criteria) {
        if (questionList == null || criteria == null) {
            return new ArrayList<>();
        }
        return questionList.searchQuestions(
                criteria.getKeyword(),
                criteria.getTopics(),
                criteria.getCourse(),
                criteria.getDifficulty()
        );
    }

    public ArrayList<Solution> getQuestionSolutions(Question question) {
        if (question == null) {
            return new ArrayList<>();
        }
        ArrayList<Solution> solutions = question.getSolutions();
        return solutions != null ? solutions : new ArrayList<>();
    }

    public ArrayList<Comment> getQuestionComments(Question question) {
        if (question == null) {
            return new ArrayList<>();
        }
        ArrayList<Comment> comments = question.getComments();
        return comments != null ? comments : new ArrayList<>();
    }

    public ArrayList<Comment> getSolutionComments(Solution solution) {
        if (solution == null) {
            return new ArrayList<>();
        }
        ArrayList<Comment> comments = solution.getComments();
        return comments != null ? comments : new ArrayList<>();
    }

    public Solution submitSolution(Question question, String content, String codeFilePath, String imagePath) {
        if (!isLoggedIn() || question == null) {
            return null;
        }
        currentUser.submitSolution(question, content, codeFilePath, imagePath);
        ArrayList<Solution> solutions = currentUser.getSolutions();
        return solutions.isEmpty() ? null : solutions.get(solutions.size() - 1);
    }

    public boolean deleteSolution(Solution solution) {
        if (!isLoggedIn() || solution == null) {
            return false;
        }
        boolean isAuthor = solution.getAuthor() != null
                && solution.getAuthor().getUserId().equals(currentUser.getUserId());
        boolean isAdmin = currentUser instanceof Contributor && ((Contributor) currentUser).isAdmin();
        if (!isAuthor && !isAdmin) {
            return false;
        }
        currentUser.getSolutions().remove(solution);
        if (questionList != null) {
            for (Question q : questionList.getQuestions()) {
                q.removeSolution(solution);
            }
        }
        return true;
    }

    public Comment addCommentToQuestion(Question question, String content) {
        if (!isLoggedIn() || question == null || content == null || content.isBlank()) {
            return null;
        }
        Comment comment = new Comment(currentUser, content,
                java.time.LocalDate.now(), 0, 0);
        question.addComment(comment);
        return comment;
    }

    public Comment addCommentToSolution(Solution solution, String content) {
        if (!isLoggedIn() || solution == null || content == null || content.isBlank()) {
            return null;
        }
        Comment comment = new Comment(currentUser, content,
                java.time.LocalDate.now(), 0, 0);
        solution.addComment(comment);
        return comment;
    }

    public boolean deleteComment(Comment comment) {
        if (!isLoggedIn() || comment == null) {
            return false;
        }
        if (questionList == null) {
            return false;
        }
        for (Question q : questionList.getQuestions()) {
            if (q.getComments() != null && q.getComments().contains(comment)) {
                q.removeComment(comment);
                return true;
            }
            for (Solution s : q.getSolutions()) {
                if (s.getComments() != null && s.getComments().contains(comment)) {
                    s.removeComment(comment);
                    return true;
                }
            }
        }
        return false;
    }

    public void upvoteQuestion(Question question) {
        if (isLoggedIn() && question != null) {
            question.upvote();
        }
    }

    public void downvoteQuestion(Question question) {
        if (isLoggedIn() && question != null) {
            question.downvote();
        }
    }

    public void upvoteSolution(Solution solution) {
        if (isLoggedIn() && solution != null) {
            solution.upvote();
        }
    }

    public void downvoteSolution(Solution solution) {
        if (isLoggedIn() && solution != null) {
            solution.downvote();
        }
    }

    public void upvoteComment(Comment comment) {
        if (isLoggedIn() && comment != null) {
            comment.upvote();
        }
    }

    public void downvoteComment(Comment comment) {
        if (isLoggedIn() && comment != null) {
            comment.downvote();
        }
    }

    public void bookmarkQuestion(Question question) {
        if (isLoggedIn() && question != null) {
            currentUser.addBookmark(question);
        }
    }

    public void removeBookmark(Question question) {
        if (isLoggedIn() && question != null) {
            currentUser.removeBookmark(question);
        }
    }

    public ArrayList<Question> getBookmarkedQuestions() {
        if (!isLoggedIn()) {
            return new ArrayList<>();
        }
        ArrayList<Question> bookmarks = currentUser.getBookmarkedQuestions();
        return bookmarks != null ? bookmarks : new ArrayList<>();
    }

    public Question createQuestion(String name, String description, QuestionType type,
            ArrayList<String> tags, ArrayList<String> hints,
            Difficulty difficulty, int goalTime,
            Course course, ArrayList<Topic> topics) {
        if (!isLoggedIn() || !(currentUser instanceof Contributor)) {
            return null;
        }
        Contributor contributor = (Contributor) currentUser;
        Question question = contributor.createQuestion(name, description, tags, hints,
                difficulty, goalTime, course, topics);
        question.setQuestionType(type);
        if (questionList != null) {
            questionList.addQuestion(question);
        }
        return question;
    }

    public boolean editQuestion(Question question, String name, String description,
            ArrayList<String> tags, ArrayList<String> hints,
            Difficulty difficulty, int goalTime,
            Course course, ArrayList<Topic> topics) {
        if (!isLoggedIn() || !(currentUser instanceof Contributor)) {
            return false;
        }
        return ((Contributor) currentUser).editQuestion(question, name, description,
                tags, hints, topics, difficulty, goalTime, course);
    }

    public boolean deleteQuestion(Question question) {
        if (!isLoggedIn() || !(currentUser instanceof Contributor)) {
            return false;
        }
        boolean deleted = ((Contributor) currentUser).deleteQuestion(question);
        if (deleted && questionList != null) {
            questionList.removeQuestion(question);
        }
        return deleted;
    }

    public void addImageToQuestion(Question question, String imagePath) {
        if (isLoggedIn() && question != null && imagePath != null) {
            question.setImagePath(imagePath);
        }
    }

    public void removeImageFromQuestion(Question question, String imagePath) {
        if (isLoggedIn() && question != null) {
            question.setImagePath(null);
        }
    }

    public User register(String username, String passwordHash, String email,
            LocalDate dateOfBirth) {
        UserList ul = UserList.getInstance();

        if (ul == null) {
            return null;
        }

        // check if username already exists
        if (ul.findUserByUsername(username) != null) {
            return null;
        }

        // check if email already exists
        if (ul.findUserByEmail(email) != null) {
            return null;
        }

        User newUser = new User(UUID.randomUUID(), username, passwordHash, email,
                dateOfBirth, AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 1, 0, LocalDate.now().plusYears(1),
                false, new ArrayList<Solution>());

        ul.addUser(newUser);
        DataWriter.saveUsers(ul.getUsers());
        return newUser;
    }
}
