package com.interview_prep_mm.model;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

/**
 * @author Phoenix Toon
 * @author Hayden Gregoire
 */
public class Facade {

    private User currentUser;
    private UserList userList;
    private QuestionList questionList;
    private Question selectedQuestion;
    private String pendingQuestionSearchKeyword;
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
        if (questionList != null) {
            DataWriter.saveQuestions(questionList.getQuestions());
        }
    }

    public User login(String username, String password) {
        if (userList == null) {
            return null;
        }
        User user = userList.findUserByUsername(username);
        if (user != null && user.verifyPassword(password)) {
            // Block non-admin accounts unless ACTIVE, but never lock admins out.
            if (!user.isAdmin() && user.getAccountStatus() != AccountStatus.ACTIVE) {
                return null;
            }
            if (PasswordHasher.needsUpgrade(user.getPasswordHash())) {
                // Legacy (unsalted hashCode) or weak hash: upgrade now that we know the password.
                user.setPasswordHash(PasswordHasher.hash(password));
                saveAll();
            }
            currentUser = user;
            return user;
        }
        return null;
    }

    /**
     * Resets a user's password. Allowed only when the caller proves they own the
     * account by supplying its current password, or when the signed-in user is an admin.
     *
     * @param targetUsername account whose password changes
     * @param currentPassword the target account's current password (may be null for an admin actor)
     * @param newPassword the new password
     * @return true if the password was changed
     */
    public boolean resetPassword(String targetUsername, String currentPassword, String newPassword) {
        if (userList == null || targetUsername == null || targetUsername.isBlank()
                || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        User target = userList.findUserByUsername(targetUsername.trim());
        if (target == null) {
            return false;
        }
        boolean actorIsAdmin = currentUser != null && currentUser.isAdmin();
        boolean actorIsTarget = currentUser != null && currentUser.getUserId() != null
                && currentUser.getUserId().equals(target.getUserId());
        boolean provesOwnership = currentPassword != null && target.verifyPassword(currentPassword);
        // The target's current password is always sufficient; otherwise only an admin may reset others.
        // A signed-in non-admin acting on their own account must still supply their current password.
        if (!(provesOwnership || (actorIsAdmin && !actorIsTarget))) {
            return false;
        }
        target.setPasswordHash(PasswordHasher.hash(newPassword));
        saveAll();
        return true;
    }

    public void logout() {
        currentUser = null;
        selectedQuestion = null;
        pendingQuestionSearchKeyword = null;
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

    public ArrayList<User> getAllUsers() {
        if (userList == null) {
            return new ArrayList<>();
        }
        return userList.getUsers();
    }

    public void setSelectedQuestion(Question question) {
        selectedQuestion = question;
    }

    public Question getSelectedQuestion() {
        return selectedQuestion;
    }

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

    public void setPendingQuestionSearchKeyword(String keyword) {
        if (keyword == null) {
            pendingQuestionSearchKeyword = null;
            return;
        }
        String trimmed = keyword.trim();
        pendingQuestionSearchKeyword = trimmed.isEmpty() ? null : trimmed;
    }

    public String consumePendingQuestionSearchKeyword() {
        String keyword = pendingQuestionSearchKeyword;
        pendingQuestionSearchKeyword = null;
        return keyword;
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
        // Count a solution submission as an attempt so streak/goal stats update.
        currentUser.attemptQuestion(question);
        ArrayList<Solution> solutions = currentUser.getSolutions();
        return solutions.isEmpty() ? null : solutions.get(solutions.size() - 1);
    }

    public boolean deleteSolution(Solution solution) {
        if (!isLoggedIn() || solution == null) {
            return false;
        }
        boolean isAuthor = solution.getAuthor() != null
                && solution.getAuthor().getUserId().equals(currentUser.getUserId());
        // Admin check now uses User.isAdmin() directly
        if (!isAuthor && !currentUser.isAdmin()) {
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

    // Voting — uses Votable interface
    public void upvote(Votable item) {
        if (isLoggedIn() && item != null) item.upvote(currentUser);
    }

    public void downvote(Votable item) {
        if (isLoggedIn() && item != null) item.downvote(currentUser);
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
        ArrayList<Question> bookmarks = new ArrayList<>();
        if (currentUser.getBookmarkedQuestions() == null) return bookmarks;
        for (String id : currentUser.getBookmarkedQuestions()) {
            Question q = questionList.findQuestionById(id);
            if (q != null) bookmarks.add(q);
        }
        return bookmarks;
    }

    public ArrayList<Question> getQuestionsCreatedByUser(User user) {
        if (questionList == null) {
            return new ArrayList<>();
        }
        return questionList.getQuestionsCreatedByUser(user);
    }

    // Contributor-specific actions — allow admins (who may be stored as Contributor or Player)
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

    // --- Admin actions — gated on User.isAdmin() ---

    public boolean promoteUser(Player player, java.io.File resume, String degree) {
        if (userList == null) {
            return false;
        }
        return userList.promoteUser(currentUser, player, resume, degree);
    }

    public boolean demoteUser(Contributor contributor) {
        if (userList == null) {
            return false;
        }
        return userList.demoteUser(currentUser, contributor);
    }

    public boolean suspendUser(User user) {
        if (userList == null) {
            return false;
        }
        return userList.suspendUser(currentUser, user);
    }

    public boolean banUser(User user) {
        if (userList == null) {
            return false;
        }
        return userList.banUser(currentUser, user);
    }

    public boolean reactivateUser(User user) {
        if (userList == null) {
            return false;
        }
        return userList.reactivateUser(currentUser, user);
    }

    public boolean grantAdmin(User user) {
        if (userList == null) {
            return false;
        }
        return userList.grantAdmin(currentUser, user);
    }

    public boolean revokeAdmin(User user) {
        if (userList == null) {
            return false;
        }
        return userList.revokeAdmin(currentUser, user);
    }

    // --- Registration ---

    public User registerContributor(String username, String password, String email,
            LocalDate dateOfBirth, String degree) {
        UserList ul = UserList.getInstance();
        if (ul == null) return null;
        if (username == null || username.isBlank() ||
                password == null || password.isBlank() ||
                email == null || email.isBlank() ||
                dateOfBirth == null) {
            return null;
        }
        if (ul.findUserByUsername(username) != null) return null;
        if (ul.findUserByEmail(email) != null) return null;

        Contributor newUser = new Contributor(
                UUID.randomUUID().toString(), username, PasswordHasher.hash(password), email,
                dateOfBirth, AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 1, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                "ACTIVE", null, degree, false);

        ul.addUser(newUser);
        DataWriter.saveUsers(ul.getUsers());
        return newUser;
    }

    public boolean exportQuestionToFile(Question question, String filePath) {
        if (question == null || filePath == null) return false;
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("========================================");
            pw.println("  " + question.getName());
            pw.println("========================================");
            pw.println();
            pw.println("Description:");
            pw.println(question.getDescription());
            pw.println();
            pw.println("Difficulty: " + question.getDifficulty());
            pw.println("Course: " + question.getCourse());
            pw.println("Goal Time: " + question.getGoalTime() + " minutes");

            if (question.getHints() != null && !question.getHints().isEmpty()) {
                pw.println();
                pw.println("Hints:");
                int i = 1;
                for (String hint : question.getHints()) {
                    pw.println("  " + i + ". " + hint);
                    i++;
                }
            }

            pw.println();
            pw.println("Solutions:");
            pw.println("----------------------------------------");
            ArrayList<Solution> solutions = question.getSolutions();
            if (solutions != null) {
                for (int j = 0; j < solutions.size(); j++) {
                    Solution sol = solutions.get(j);
                    pw.println("Solution " + (j + 1) + ":");
                    String authorName = sol.getAuthor() != null ? sol.getAuthor().getUsername() : "unknown";
                    pw.println("  Author: " + authorName);
                    pw.println("  Content: " + sol.getContent());
                    if (sol.getCodeFile() != null && !sol.getCodeFile().isEmpty()) {
                        pw.println("  Code File: " + sol.getCodeFile());
                    }
                    pw.println("  Submitted: " + sol.getSubmittedAt());
                    pw.println("  Votes: +" + sol.getUpvotes() + " / -" + sol.getDownvotes());
                    if (sol.getComments() != null && !sol.getComments().isEmpty()) {
                        pw.println("  Comments:");
                        for (Comment c : sol.getComments()) {
                            String cAuthor = c.getAuthor() != null ? c.getAuthor().getUsername() : "unknown";
                            pw.println("    - " + cAuthor + " (" + c.getCreatedAt() + "): " + c.getContent());
                        }
                    }
                    pw.println();
                }
            }

            ArrayList<Comment> comments = question.getComments();
            if (comments != null && !comments.isEmpty()) {
                pw.println("Question Comments:");
                pw.println("----------------------------------------");
                for (Comment c : comments) {
                    String cAuthor = c.getAuthor() != null ? c.getAuthor().getUsername() : "unknown";
                    pw.println("  " + cAuthor + " (" + c.getCreatedAt() + "): " + c.getContent());
                }
                pw.println();
            }

            pw.println("========================================");
            pw.println("  Exported on " + LocalDate.now());
            pw.println("========================================");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean submitContributorApplication(String statement, String sourceFilePath) {
        if (!isLoggedIn() || !(currentUser instanceof Player player)) {
            return false;
        }
        if (statement == null || statement.isBlank() || sourceFilePath == null || sourceFilePath.isBlank()) {
            return false;
        }

        try {
            Path sourcePath = Path.of(sourceFilePath);
            if (!Files.exists(sourcePath) || Files.isDirectory(sourcePath)) {
                return false;
            }

            Path uploadDirectory = Path.of("uploads", "contributor-applications");
            Files.createDirectories(uploadDirectory);

            String originalName = sourcePath.getFileName().toString();
            String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path destinationPath = uploadDirectory.resolve(player.getUserId() + "_" + System.currentTimeMillis() + "_" + safeName);
            Files.copy(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);

            player.setContributorApplicationStatement(statement.trim());
            player.setContributorApplicationFilePath(destinationPath.toAbsolutePath().toString());
            saveAll();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public User register(String username, String passwordHash, String email,
            LocalDate dateOfBirth) {
        UserList ul = UserList.getInstance();

        if (ul == null) {
            return null;
        }

        if (username == null || username.isBlank() ||
        passwordHash == null || passwordHash.isBlank() ||
        email == null || email.isBlank() ||
        dateOfBirth == null) {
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

        User newUser = new Player(UUID.randomUUID().toString(), username, PasswordHasher.hash(passwordHash), email,
                dateOfBirth, AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 1, 0, LocalDate.now().plusYears(1),
                false, new ArrayList<Solution>());

        ul.addUser(newUser);
        DataWriter.saveUsers(ul.getUsers());
        return newUser;
    }
}