package com.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Comment;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionList;
import com.interview_prep_mm.model.QuestionType;
import com.interview_prep_mm.model.SearchCriteria;
import com.interview_prep_mm.model.Solution;
import com.interview_prep_mm.model.User;
import com.interview_prep_mm.model.UserList;

/**
 * @author Phoenix Toon
 * Unit tests for Facade, {@link Facade}
 *
 * +---------------------------------------------+---------------------------------------------------------------+
 * | Test                                        | Reasoning                                                     |
 * +---------------------------------------------+---------------------------------------------------------------+
 * | testGetInstance_notNull                     | singleton must exist before any facade calls can be made      |
 * | testGetInstance_returnsSameInstance         | singleton must always return the same object, not a copy      |
 * | testLogin_correctCredentials_returnsUser    | valid credentials should authenticate and return the user     |
 * | testLogin_correctCredentials_setsCurrentUser| a successful login must set the active session user           |
 * | testLogin_wrongPassword_returnsNull         | wrong password must be rejected, not partially accepted       |
 * | testLogin_wrongPassword_doesNotSetCurrentUser| failed login must not pollute the current user session       |
 * | testLogin_unknownUsername_returnsNull       | nonexistent user must not authenticate                        |
 * | testLogin_setsIsLoggedInTrue                | login must flip the session flag so the app knows who's in   |
 * | testLogout_clearsCurrentUser                | logout must wipe the session so no user bleeds into next use  |
 * | testLogout_setsIsLoggedInFalse              | logout must reset the flag or isLoggedIn becomes meaningless  |
 * | testIsLoggedIn_falseWhenNotLoggedIn         | default state before any login must be not logged in          |
 * | testGetCurrentUser_nullWhenNotLoggedIn      | no session means no current user, null is the correct answer  |
 * | testRegister_validInput_returnsUser         | valid registration data must produce a real user object       |
 * | testRegister_validInput_addsToUserList      | new user must actually be persisted in the user list          |
 * | testRegister_duplicateUsername_returnsNull  | duplicate usernames would break lookup uniqueness             |
 * | testBanUser_asAdmin_setsStatusToBanned      | admin action must change target's account status              |
 * | testBanUser_notLoggedIn_returnsFalse        | unauthenticated callers must not be able to ban anyone        |
 * | testBanUser_nullUser_returnsFalse           | null target must be rejected gracefully without crashing      |
 * | testGrantAdmin_notLoggedIn_returnsFalse     | privilege escalation must require an active admin session     |
 * | testGrantAdmin_asAdmin_setsAdminTrue        | admin must be able to grant admin rights to another user      |
 * | testGrantAdmin_nullUser_returnsFalse        | granting admin on null must not throw or silently succeed     |
 * | testRevokeAdmin_notLoggedIn_returnsFalse    | revoking privileges also requires an active admin session     |
 * | testRevokeAdmin_nullUser_returnsFalse       | null target for revoke must be handled safely                 |
 * | testRevokeAdmin_asAdmin_setsAdminFalse      | admin must be able to remove another user's admin flag        |
 * | testPromoteUser_notLoggedIn_returnsFalse    | promotion is an admin action and must require authentication  |
 * | testPromoteUser_asAdmin_replacesWithContrib | promoting a player must swap their type to Contributor        |
 * | testPromoteUser_asAdmin_preservesSameUserId | promotion must not change the user's identity/primary key     |
 * | testPromoteUser_asAdmin_newContribNotAdmin  | a freshly promoted contributor must not inherit admin rights  |
 * | testDemoteUser_notLoggedIn_returnsFalse     | demotion is an admin action and must require authentication   |
 * | testDemoteUser_asAdmin_replacesWithPlayer   | demoting a contributor must swap their type back to Player    |
 * | testDemoteUser_asAdmin_preservesSameUserId  | demotion must not change the user's identity/primary key      |
 * | testDemoteUser_asAdmin_removesContribType   | demoted user must no longer be an instance of Contributor     |
 * +---------------------------------------------+---------------------------------------------------------------+
 */

public class FacadeTest {

    // Helpers

    private void resetSystem() {
        TestHelper.resetAllSingletons();
    }

    private Facade makeFacadeWithData() {
        resetSystem();

        Facade facade = Facade.getInstance();
        facade.initialize();

        UserList.getInstance().getUsers().clear();
        QuestionList.getInstance().getQuestions().clear();

        Player player = makePlayer("p-001", "alice", "alicepass", "alice@test.com");
        Contributor contributor = makeContributor("c-001", "sally", "sallypass", "sally@test.com", false);
        Contributor admin = makeContributor("a-001", "adminUser", "adminpass", "admin@test.com", true);
        Question question = makeQuestion("q-001", "Binary Search");

        UserList.getInstance().addUser(player);
        UserList.getInstance().addUser(contributor);
        UserList.getInstance().addUser(admin);
        QuestionList.getInstance().addQuestion(question);

        return facade;
    }

    private Player makePlayer(String id, String username, String password, String email) {
        return new Player(
                id, username, String.valueOf(password.hashCode()),
                email, LocalDate.of(2000, 1, 1), AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }

    private Contributor makeContributor(String id, String username, String password, String email, boolean isAdmin) {
        return new Contributor(
                id, username, String.valueOf(password.hashCode()),
                email, LocalDate.of(1998, 5, 10), AccountStatus.ACTIVE, LocalDate.now(),
                0, 0, LocalDate.now(), 3, 0, LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), "APPROVED", null, "B.S.", isAdmin);
    }

    private Question makeQuestion(String id, String name) {
        return new Question(
                id, name, "Implement " + name,
                QuestionType.FREE_RESPONSE, Difficulty.EASY, 10, Course.CSCE146, LocalDate.now(),
                0, 0, false, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    // singleton

    @Test
    public void testGetInstance_notNull() {
        Facade facade = makeFacadeWithData();
        assertNotNull(facade);
    }

    @Test
    public void testGetInstance_returnsSameInstance() {
        Facade facade = makeFacadeWithData();
        assertSame(facade, Facade.getInstance());
    }

    // login() logout() isLoggedIn() getCurrentUser()

    @Test
    public void testLogin_correctCredentials_returnsUser() {
        Facade facade = makeFacadeWithData();

        User result = facade.login("alice", "alicepass");

        assertNotNull(result);
        assertEquals("alice", result.getUsername());
    }

    @Test
    public void testLogin_correctCredentials_setsCurrentUser() {
        Facade facade = makeFacadeWithData();

        facade.login("alice", "alicepass");

        assertNotNull(facade.getCurrentUser());
        assertEquals("alice", facade.getCurrentUser().getUsername());
    }

    @Test
    public void testLogin_wrongPassword_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.login("alice", "wrongpassword");

        assertNull(result);
    }

    @Test
    public void testLogin_wrongPassword_doesNotSetCurrentUser() {
        Facade facade = makeFacadeWithData();

        facade.login("alice", "wrongpassword");

        assertNull(facade.getCurrentUser());
    }

    @Test
    public void testLogin_unknownUsername_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.login("nobody", "alicepass");

        assertNull(result);
    }

    @Test
    public void testLogin_setsIsLoggedInTrue() {
        Facade facade = makeFacadeWithData();

        facade.login("alice", "alicepass");

        assertTrue(facade.isLoggedIn());
    }

    @Test
    public void testLogout_clearsCurrentUser() {
        Facade facade = makeFacadeWithData();
        facade.login("alice", "alicepass");

        facade.logout();

        assertNull(facade.getCurrentUser());
    }

    @Test
    public void testLogout_setsIsLoggedInFalse() {
        Facade facade = makeFacadeWithData();
        facade.login("alice", "alicepass");

        facade.logout();

        assertFalse(facade.isLoggedIn());
    }

    @Test
    public void testIsLoggedIn_falseWhenNotLoggedIn() {
        Facade facade = makeFacadeWithData();
        assertFalse(facade.isLoggedIn());
    }

    @Test
    public void testGetCurrentUser_nullWhenNotLoggedIn() {
        Facade facade = makeFacadeWithData();
        assertNull(facade.getCurrentUser());
    }

    // register()

    @Test
    public void testRegister_validInput_returnsUser() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("newuser", "newpass", "new@test.com", LocalDate.of(2001, 6, 15));

        assertNotNull(result);
        assertEquals("newuser", result.getUsername());
    }

    @Test
    public void testRegister_validInput_addsToUserList() {
        Facade facade = makeFacadeWithData();

        facade.register("newuser", "newpass", "new@test.com", LocalDate.of(2001, 6, 15));

        assertNotNull(UserList.getInstance().findUserByUsername("newuser"));
    }

    @Test
    public void testRegister_duplicateUsername_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("alice", "somepass", "other@test.com", LocalDate.of(2001, 6, 15));

        assertNull(result);
    }

    @Test
    public void testRegister_duplicateEmail_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("brandnew", "somepass", "alice@test.com", LocalDate.of(2001, 6, 15));

        assertNull(result);
    }

    @Test
    public void testRegister_blankUsername_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("", "somepass", "x@test.com", LocalDate.of(2001, 6, 15));

        assertNull(result);
    }

    @Test
    public void testRegister_blankPassword_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("brandnew", "", "x@test.com", LocalDate.of(2001, 6, 15));

        assertNull(result);
    }

    @Test
    public void testRegister_blankEmail_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("brandnew", "somepass", "", LocalDate.of(2001, 6, 15));

        assertNull(result);
    }

    @Test
    public void testRegister_nullDateOfBirth_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.register("brandnew", "somepass", "x@test.com", null);

        assertNull(result);
    }

    // registerContributor()

    @Test
    public void testRegisterContributor_validInput_returnsContributor() {
        Facade facade = makeFacadeWithData();

        User result = facade.registerContributor("newcontrib", "cpass", "newcontrib@test.com",
                LocalDate.of(1999, 3, 10), "B.S.");

        assertNotNull(result);
        assertTrue(result instanceof Contributor);
    }

    @Test
    public void testRegisterContributor_duplicateUsername_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.registerContributor("sally", "cpass", "other@test.com",
                LocalDate.of(1999, 3, 10), "B.S.");

        assertNull(result);
    }

    @Test
    public void testRegisterContributor_blankUsername_returnsNull() {
        Facade facade = makeFacadeWithData();

        User result = facade.registerContributor("", "cpass", "x@test.com",
                LocalDate.of(1999, 3, 10), "B.S.");

        assertNull(result);
    }

    // searchQuestions()

    @Test
    public void testSearchQuestions_byKeyword_returnsMatch() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(new SearchCriteria("Binary", null, null, null));

        assertEquals(1, results.size());
        assertEquals("Binary Search", results.get(0).getName());
    }

    @Test
    public void testSearchQuestions_byKeywordNoMatch_returnsEmpty() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(new SearchCriteria("zzzzz", null, null, null));

        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchQuestions_byDifficulty_returnsMatch() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(new SearchCriteria(null, null, null, Difficulty.EASY));

        assertEquals(1, results.size());
    }

    @Test
    public void testSearchQuestions_byDifficultyNoMatch_returnsEmpty() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(new SearchCriteria(null, null, null, Difficulty.HARD));

        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchQuestions_byCourse_returnsMatch() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(new SearchCriteria(null, null, Course.CSCE146, null));

        assertEquals(1, results.size());
    }

    @Test
    public void testSearchQuestions_allNullCriteria_returnsAll() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(new SearchCriteria(null, null, null, null));

        assertEquals(1, results.size());
    }

    @Test
    public void testSearchQuestions_nullCriteria_returnsEmpty() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> results = facade.searchQuestions(null);

        assertTrue(results.isEmpty());
    }

    // getDailyQuestion() getAllQuestions()

    @Test
    public void testGetDailyQuestion_notNull() {
        Facade facade = makeFacadeWithData();

        Question daily = facade.getDailyQuestion();

        assertNotNull(daily);
    }

    @Test
    public void testGetDailyQuestion_isDeterministic() {
        Facade facade = makeFacadeWithData();

        Question first = facade.getDailyQuestion();
        Question second = facade.getDailyQuestion();

        assertEquals(first, second);
    }

    @Test
    public void testGetAllQuestions_returnsLoadedQuestions() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> all = facade.getAllQuestions();

        assertEquals(1, all.size());
    }

    // bookmarkQuestion() removeBookmark() getBookmarkedQuestions()

    @Test
    public void testBookmarkQuestion_addsToBookmarks() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        facade.bookmarkQuestion(question);

        assertTrue(facade.getBookmarkedQuestions().contains(question));
    }

    @Test
    public void testBookmarkQuestion_notLoggedIn_doesNothing() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");

        facade.bookmarkQuestion(question);

        assertFalse(facade.isLoggedIn());
    }

    @Test
    public void testRemoveBookmark_removesFromBookmarks() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        facade.bookmarkQuestion(question);

        facade.removeBookmark(question);

        assertFalse(facade.getBookmarkedQuestions().contains(question));
    }

    @Test
    public void testGetBookmarkedQuestions_notLoggedIn_returnsEmpty() {
        Facade facade = makeFacadeWithData();

        ArrayList<Question> bookmarks = facade.getBookmarkedQuestions();

        assertTrue(bookmarks.isEmpty());
    }

    // submitSolution() deleteSolution() getQuestionSolutions()

    @Test
    public void testSubmitSolution_loggedIn_returnsSolution() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        Solution solution = facade.submitSolution(question, "my answer", null, null);

        assertNotNull(solution);
    }

    @Test
    public void testSubmitSolution_loggedIn_addsToQuestion() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        facade.submitSolution(question, "my answer", null, null);

        assertEquals(1, facade.getQuestionSolutions(question).size());
    }

    @Test
    public void testSubmitSolution_loggedIn_updatesCurrentProgress() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        facade.submitSolution(question, "my answer", null, null);

        assertEquals(1, facade.getCurrentUser().getCurrentProgress());
    }

    @Test
    public void testSubmitSolution_loggedIn_updatesCurrentStreak() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        facade.submitSolution(question, "my answer", null, null);

        assertEquals(1, facade.getCurrentUser().getCurrentStreak());
    }

    @Test
    public void testSubmitSolution_notLoggedIn_returnsNull() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");

        Solution solution = facade.submitSolution(question, "my answer", null, null);

        assertNull(solution);
    }

    @Test
    public void testSubmitSolution_nullQuestion_returnsNull() {
        Facade facade = makeFacadeWithData();
        facade.login("alice", "alicepass");

        Solution solution = facade.submitSolution(null, "my answer", null, null);

        assertNull(solution);
    }

    @Test
    public void testDeleteSolution_byAuthor_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        Solution solution = facade.submitSolution(question, "my answer", null, null);

        boolean deleted = facade.deleteSolution(solution);

        assertTrue(deleted);
    }

    @Test
    public void testDeleteSolution_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        Solution solution = facade.submitSolution(question, "my answer", null, null);
        facade.logout();

        boolean deleted = facade.deleteSolution(solution);

        assertFalse(deleted);
    }

    @Test
    public void testGetQuestionSolutions_nullQuestion_returnsEmpty() {
        Facade facade = makeFacadeWithData();
        assertTrue(facade.getQuestionSolutions(null).isEmpty());
    }

    // addCommentToQuestion() addCommentToSolution() deleteComment() getQuestionComments() getSolutionComments()

    @Test
    public void testAddCommentToQuestion_loggedIn_returnsComment() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        Comment comment = facade.addCommentToQuestion(question, "great question!");

        assertNotNull(comment);
        assertEquals("great question!", comment.getContent());
    }

    @Test
    public void testAddCommentToQuestion_notLoggedIn_returnsNull() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");

        Comment comment = facade.addCommentToQuestion(question, "great question!");

        assertNull(comment);
    }

    @Test
    public void testAddCommentToQuestion_blankContent_returnsNull() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        Comment comment = facade.addCommentToQuestion(question, "   ");

        assertNull(comment);
    }

    @Test
    public void testAddCommentToQuestion_nullQuestion_returnsNull() {
        Facade facade = makeFacadeWithData();
        facade.login("alice", "alicepass");

        Comment comment = facade.addCommentToQuestion(null, "some comment");

        assertNull(comment);
    }

    @Test
    public void testAddCommentToSolution_loggedIn_returnsComment() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        Solution solution = facade.submitSolution(question, "my answer", null, null);

        Comment comment = facade.addCommentToSolution(solution, "nice solution!");

        assertNotNull(comment);
    }

    @Test
    public void testAddCommentToSolution_notLoggedIn_returnsNull() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        Solution solution = facade.submitSolution(question, "my answer", null, null);
        facade.logout();

        Comment comment = facade.addCommentToSolution(solution, "nice solution!");

        assertNull(comment);
    }

    @Test
    public void testDeleteComment_removesFromQuestion() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        Comment comment = facade.addCommentToQuestion(question, "delete me");

        boolean deleted = facade.deleteComment(comment);

        assertTrue(deleted);
        assertFalse(facade.getQuestionComments(question).contains(comment));
    }

    @Test
    public void testDeleteComment_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");
        Comment comment = facade.addCommentToQuestion(question, "delete me");
        facade.logout();

        assertFalse(facade.deleteComment(comment));
    }

    @Test
    public void testGetQuestionComments_nullQuestion_returnsEmpty() {
        Facade facade = makeFacadeWithData();
        assertTrue(facade.getQuestionComments(null).isEmpty());
    }

    @Test
    public void testGetSolutionComments_nullSolution_returnsEmpty() {
        Facade facade = makeFacadeWithData();
        assertTrue(facade.getSolutionComments(null).isEmpty());
    }

    // createQuestion() editQuestion() deleteQuestion()

    @Test
    public void testCreateQuestion_asContributor_returnsQuestion() {
        Facade facade = makeFacadeWithData();
        facade.login("sally", "sallypass");

        Question question = facade.createQuestion("New Q", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.MEDIUM,
                15, Course.CSCE240, new ArrayList<>());

        assertNotNull(question);
        assertEquals("New Q", question.getName());
    }

    @Test
    public void testCreateQuestion_asContributor_addsToQuestionList() {
        Facade facade = makeFacadeWithData();
        facade.login("sally", "sallypass");

        facade.createQuestion("New Q", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.MEDIUM,
                15, Course.CSCE240, new ArrayList<>());

        assertNotNull(QuestionList.getInstance().findQuestionByName("New Q"));
    }

    @Test
    public void testCreateQuestion_asPlayer_returnsNull() {
        Facade facade = makeFacadeWithData();
        facade.login("alice", "alicepass");

        Question question = facade.createQuestion("New Q", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.MEDIUM,
                15, Course.CSCE240, new ArrayList<>());

        assertNull(question);
    }

    @Test
    public void testCreateQuestion_notLoggedIn_returnsNull() {
        Facade facade = makeFacadeWithData();

        Question question = facade.createQuestion("New Q", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.MEDIUM,
                15, Course.CSCE240, new ArrayList<>());

        assertNull(question);
    }

    @Test
    public void testEditQuestion_byOwner_returnsTrue() {
        Facade facade = makeFacadeWithData();
        facade.login("sally", "sallypass");
        Question question = facade.createQuestion("Old Name", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.EASY,
                10, Course.CSCE146, new ArrayList<>());

        boolean edited = facade.editQuestion(question, "New Name", "new desc",
                new ArrayList<>(), new ArrayList<>(), Difficulty.HARD,
                20, Course.CSCE240, new ArrayList<>());

        assertTrue(edited);
        assertEquals("New Name", question.getName());
    }

    @Test
    public void testEditQuestion_byNonOwner_returnsFalse() {
        Facade facade = makeFacadeWithData();
        facade.login("sally", "sallypass");
        Question question = facade.createQuestion("Old Name", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.EASY,
                10, Course.CSCE146, new ArrayList<>());
        facade.logout();
        facade.login("alice", "alicepass");

        boolean edited = facade.editQuestion(question, "Hacked", "hacked",
                new ArrayList<>(), new ArrayList<>(), Difficulty.HARD,
                20, Course.CSCE240, new ArrayList<>());

        assertFalse(edited);
    }

    @Test
    public void testDeleteQuestion_byOwner_returnsTrue() {
        Facade facade = makeFacadeWithData();
        facade.login("sally", "sallypass");
        Question question = facade.createQuestion("Delete Me", "desc", QuestionType.FREE_RESPONSE,
                new ArrayList<>(), new ArrayList<>(), Difficulty.EASY,
                10, Course.CSCE146, new ArrayList<>());

        boolean deleted = facade.deleteQuestion(question);

        assertTrue(deleted);
        assertNull(QuestionList.getInstance().findQuestionByName("Delete Me"));
    }

    @Test
    public void testDeleteQuestion_asPlayer_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Question question = QuestionList.getInstance().findQuestionById("q-001");
        facade.login("alice", "alicepass");

        boolean deleted = facade.deleteQuestion(question);

        assertFalse(deleted);
    }

    // admin actions

    @Test
    public void testSuspendUser_asAdmin_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        boolean result = facade.suspendUser(player);

        assertTrue(result);
        assertEquals(AccountStatus.SUSPENDED, player.getAccountStatus());
    }

    @Test
    public void testSuspendUser_asNonAdmin_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("alice", "alicepass");

        boolean result = facade.suspendUser(contributor);

        assertFalse(result);
    }

    @Test
    public void testSuspendUser_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");

        assertFalse(facade.suspendUser(player));
    }

    @Test
    public void testBanUser_asAdmin_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        boolean result = facade.banUser(player);

        assertTrue(result);
        assertEquals(AccountStatus.BANNED, player.getAccountStatus());
    }

    @Test
    public void testBanUser_asNonAdmin_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("alice", "alicepass");

        assertFalse(facade.banUser(contributor));
    }

    @Test
    public void testGrantAdmin_asAdmin_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        boolean result = facade.grantAdmin(player);

        assertTrue(result);
        assertTrue(player.isAdmin());
    }

    @Test
    public void testGrantAdmin_toSelf_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor admin = (Contributor) UserList.getInstance().findUserByUsername("adminUser");
        facade.login("adminUser", "adminpass");

        assertFalse(facade.grantAdmin(admin));
    }

    @Test
    public void testGrantAdmin_toBannedUser_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        player.setAccountStatus(AccountStatus.BANNED);
        facade.login("adminUser", "adminpass");

        assertFalse(facade.grantAdmin(player));
    }

    @Test
    public void testGrantAdmin_asNonAdmin_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("alice", "alicepass");

        assertFalse(facade.grantAdmin(contributor));
    }

    @Test
    public void testRevokeAdmin_asAdmin_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        contributor.setAdmin(true);
        facade.login("adminUser", "adminpass");

        boolean result = facade.revokeAdmin(contributor);

        assertTrue(result);
        assertFalse(contributor.isAdmin());
    }

    @Test
    public void testRevokeAdmin_toSelf_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor admin = (Contributor) UserList.getInstance().findUserByUsername("adminUser");
        facade.login("adminUser", "adminpass");

        assertFalse(facade.revokeAdmin(admin));
    }

    @Test
    public void testRevokeAdmin_asNonAdmin_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("alice", "alicepass");

        assertFalse(facade.revokeAdmin(contributor));
    }

    // promoteUser() demoteUser()

    @Test
    public void testPromoteUser_asAdmin_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        boolean result = facade.promoteUser(player, null, "B.S.");

        assertTrue(result);
    }

    @Test
    public void testPromoteUser_asNonAdmin_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("sally", "sallypass");

        assertFalse(facade.promoteUser(player, null, "B.S."));
    }

    @Test
    public void testDemoteUser_asAdmin_returnsTrue() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("adminUser", "adminpass");

        boolean result = facade.demoteUser(contributor);

        assertTrue(result);
    }

    @Test
    public void testDemoteUser_asNonAdmin_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("alice", "alicepass");

        assertFalse(facade.demoteUser(contributor));
    }
    
    // suspendUser()


    @Test
    public void testSuspendUser_asAdmin_setsStatusToSuspended() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        facade.suspendUser(player);

        assertEquals(AccountStatus.SUSPENDED, player.getAccountStatus());
    }

    @Test
    public void testSuspendUser_nullUser_returnsFalse() {
        Facade facade = makeFacadeWithData();
        facade.login("adminUser", "adminpass");

        boolean result = facade.suspendUser(null);

        assertFalse(result);
    }


    // banUser()

    @Test
    public void testBanUser_asAdmin_setsStatusToBanned() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("adminUser", "adminpass");

        facade.banUser(contributor);

        assertEquals(AccountStatus.BANNED, contributor.getAccountStatus());
    }

    @Test
    public void testBanUser_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");

        boolean result = facade.banUser(player);

        assertFalse(result);
    }

    @Test
    public void testBanUser_nullUser_returnsFalse() {
        Facade facade = makeFacadeWithData();
        facade.login("adminUser", "adminpass");

        boolean result = facade.banUser(null);

        assertFalse(result);
    }


    // grantAdmin()

    @Test
    public void testGrantAdmin_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");

        boolean result = facade.grantAdmin(player);

        assertFalse(result);
    }

    @Test
    public void testGrantAdmin_asAdmin_setsAdminTrue() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        facade.grantAdmin(player);

        assertTrue(player.isAdmin());
    }

    @Test
    public void testGrantAdmin_nullUser_returnsFalse() {
        Facade facade = makeFacadeWithData();
        facade.login("adminUser", "adminpass");

        boolean result = facade.grantAdmin(null);

        assertFalse(result);
    }


    // revokeAdmin()

    @Test
    public void testRevokeAdmin_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        contributor.setAdmin(true);

        boolean result = facade.revokeAdmin(contributor);

        assertFalse(result);
    }

    @Test
    public void testRevokeAdmin_nullUser_returnsFalse() {
        Facade facade = makeFacadeWithData();
        facade.login("adminUser", "adminpass");

        boolean result = facade.revokeAdmin(null);

        assertFalse(result);
    }

    @Test
    public void testRevokeAdmin_asAdmin_setsAdminFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        contributor.setAdmin(true);
        facade.login("adminUser", "adminpass");

        facade.revokeAdmin(contributor);

        assertFalse(contributor.isAdmin());
    }


    // promoteUser()

    @Test
    public void testPromoteUser_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");

        boolean result = facade.promoteUser(player, null, "B.S.");

        assertFalse(result);
    }

    @Test
    public void testPromoteUser_asAdmin_replacesPlayerWithContributorInUserList() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        boolean result = facade.promoteUser(player, null, "B.S.");

        User updatedUser = UserList.getInstance().findUserByUsername("alice");
        assertTrue(result);
        assertNotNull(updatedUser);
        assertTrue(updatedUser instanceof Contributor);
    }

    @Test
    public void testPromoteUser_asAdmin_preservesSameUserId() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        String originalId = player.getUserId();
        facade.login("adminUser", "adminpass");

        facade.promoteUser(player, null, "B.S.");

        User updatedUser = UserList.getInstance().findUserByUsername("alice");
        assertEquals(originalId, updatedUser.getUserId());
    }

    @Test
    public void testPromoteUser_asAdmin_newContributorIsNotAdmin() {
        Facade facade = makeFacadeWithData();
        Player player = (Player) UserList.getInstance().findUserByUsername("alice");
        facade.login("adminUser", "adminpass");

        facade.promoteUser(player, null, "B.S.");

        User updatedUser = UserList.getInstance().findUserByUsername("alice");
        assertTrue(updatedUser instanceof Contributor);
        assertFalse(updatedUser.isAdmin());
    }


    // demoteUser()

    @Test
    public void testDemoteUser_notLoggedIn_returnsFalse() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");

        boolean result = facade.demoteUser(contributor);

        assertFalse(result);
    }

    @Test
    public void testDemoteUser_asAdmin_replacesContributorWithPlayerInUserList() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("adminUser", "adminpass");

        boolean result = facade.demoteUser(contributor);

        User updatedUser = UserList.getInstance().findUserByUsername("sally");
        assertTrue(result);
        assertNotNull(updatedUser);
        assertTrue(updatedUser instanceof Player);
        assertFalse(updatedUser instanceof Contributor);
    }

    @Test
    public void testDemoteUser_asAdmin_preservesSameUserId() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        String originalId = contributor.getUserId();
        facade.login("adminUser", "adminpass");

        facade.demoteUser(contributor);

        User updatedUser = UserList.getInstance().findUserByUsername("sally");
        assertEquals(originalId, updatedUser.getUserId());
    }

    @Test
    public void testDemoteUser_asAdmin_removesContributorType() {
        Facade facade = makeFacadeWithData();
        Contributor contributor = (Contributor) UserList.getInstance().findUserByUsername("sally");
        facade.login("adminUser", "adminpass");

        facade.demoteUser(contributor);

        User updatedUser = UserList.getInstance().findUserByUsername("sally");
        assertNotNull(updatedUser);
        assertFalse(updatedUser instanceof Contributor);
    }
}