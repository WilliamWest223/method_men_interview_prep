package com.model;
 
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Course;
import com.interview_prep_mm.model.Difficulty;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.Question;
import com.interview_prep_mm.model.QuestionType;

/**
 * @author Phoenix Toon
 * Unit tests for streak and goal-progress logic
 *
 * Covers: updateStreak(), resetStreak() ,incrementGoalProgress(), resetGoalProgress(), isGoalMet(), attemptQuestion()
 * 
 * Each test uses a fresh Player instance so there is no shared state.
 */
public class StreakAndGoalTest {
 
    //Helpers
 
    /**
     * Builds a Player with full control over streak-related fields.
     * goalLimit = questionsPerDay
     */
    private Player makePlayer(int currentStreak, int longestStreak,
                              LocalDate lastActivityDate, int currentProgress,
                              int goalLimit) {
        return new Player(
                "test-id", "tester", String.valueOf("pass".hashCode()),
                "tester@test.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(),
                currentStreak, longestStreak, lastActivityDate,
                goalLimit,        // questionsPerDay == the daily goal limit
                currentProgress,
                LocalDate.now().plusYears(1),
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }
 
    /** Minimal player streak and progress both start at 0, no prior activity. */
    private Player freshPlayer() {
        return makePlayer(0, 0, null, 0, 3);
    }
 
    /** Builds a minimal Question that doesn't need real JSON data. */
    private Question makeQuestion(String id) {
        return new Question(
                id, "Test Q", "desc", QuestionType.FREE_RESPONSE,
                Difficulty.EASY, 10, Course.CSCE146, LocalDate.now(),
                0, 0, false, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    //  updateStreak()
 
    /** First ever activity lastActivityDate is null so streak starts at 1. */
    @Test
    public void testUpdateStreak_firstActivity_streakBecomesOne() {
        Player p = makePlayer(0, 0, null, 0, 1);
        int result = p.updateStreak();
        assertEquals(1, result);
        assertEquals(1, p.getCurrentStreak());
    }
 
    /** First activity also updates lastActivityDate to today. */
    @Test
    public void testUpdateStreak_firstActivity_setsLastActivityDateToToday() {
        Player p = makePlayer(0, 0, null, 0, 1);
        p.updateStreak();
        assertEquals(LocalDate.now(), p.getLastActivityDate());
    }
 
    /** Activity on consecutive days so streak increments. */
    @Test
    public void testUpdateStreak_consecutiveDay_incrementsStreak() {
        Player p = makePlayer(4, 4, LocalDate.now().minusDays(1), 0, 1);
        int result = p.updateStreak();
        assertEquals(5, result);
        assertEquals(5, p.getCurrentStreak());
    }
 
    /** Calling updateStreak twice on the same day must not double-count. */
    @Test
    public void testUpdateStreak_sameDay_doesNotIncrement() {
        Player p = makePlayer(5, 5, LocalDate.now(), 0, 1);
        int result = p.updateStreak();
        assertEquals(5, result);   // unchanged
        assertEquals(5, p.getCurrentStreak());
    }
 
    /** Activity after a gap of 2+ days resets streak to 1. */
    @Test
    public void testUpdateStreak_brokenStreak_resetsToOne() {
        Player p = makePlayer(7, 10, LocalDate.now().minusDays(2), 0, 1);
        int result = p.updateStreak();
        assertEquals(1, result);
        assertEquals(1, p.getCurrentStreak());
    }
 
    /** Broken streak must not lower the longestStreak record. */
    @Test
    public void testUpdateStreak_brokenStreak_preservesLongestStreak() {
        Player p = makePlayer(7, 10, LocalDate.now().minusDays(2), 0, 1);
        p.updateStreak();
        assertEquals(10, p.getLongestStreak());
    }
 
    /** A new personal best on a consecutive day updates longestStreak. */
    @Test
    public void testUpdateStreak_newPersonalBest_updatesLongestStreak() {
        Player p = makePlayer(9, 9, LocalDate.now().minusDays(1), 0, 1);
        p.updateStreak();
        assertEquals(10, p.getCurrentStreak());
        assertEquals(10, p.getLongestStreak());
    }
 
    /** Consecutive-day activity that doesn't beat the record leaves longestStreak alone. */
    @Test
    public void testUpdateStreak_notNewBest_longestStreakUnchanged() {
        Player p = makePlayer(3, 20, LocalDate.now().minusDays(1), 0, 1);
        p.updateStreak();
        assertEquals(4, p.getCurrentStreak());
        assertEquals(20, p.getLongestStreak()); // record untouched
    }
 
    /** After a broken streak the lastActivityDate is still updated to today. */
    @Test
    public void testUpdateStreak_brokenStreak_updatesLastActivityDate() {
        Player p = makePlayer(5, 5, LocalDate.now().minusDays(3), 0, 1);
        p.updateStreak();
        assertEquals(LocalDate.now(), p.getLastActivityDate());
    }
 
    //  resetStreak()
 
    @Test
    public void testResetStreak_returnsZero() {
        Player p = makePlayer(12, 20, LocalDate.now(), 0, 1);
        int result = p.resetStreak();
        assertEquals(0, result);
    }
 
    @Test
    public void testResetStreak_currentStreakIsZero() {
        Player p = makePlayer(12, 20, LocalDate.now(), 0, 1);
        p.resetStreak();
        assertEquals(0, p.getCurrentStreak());
    }
 
    /** resetStreak must NOT touch longestStreak. */
    @Test
    public void testResetStreak_longestStreakPreserved() {
        Player p = makePlayer(12, 20, LocalDate.now(), 0, 1);
        p.resetStreak();
        assertEquals(20, p.getLongestStreak());
    }
 
    @Test
    public void testResetStreak_alreadyZeroStaysZero() {
        Player p = makePlayer(0, 0, null, 0, 1);
        int result = p.resetStreak();
        assertEquals(0, result);
    }
 
    //  incrementGoalProgress() / resetGoalProgress() / isGoalMet()
 
    @Test
    public void testIncrementGoalProgress_increasesProgressByOne() {
        Player p = makePlayer(0, 0, null, 2, 5);
        p.incrementGoalProgress();
        assertEquals(3, p.getCurrentProgress());
    }
 
    @Test
    public void testIncrementGoalProgress_multipleIncrements() {
        Player p = makePlayer(0, 0, null, 0, 5);
        p.incrementGoalProgress();
        p.incrementGoalProgress();
        p.incrementGoalProgress();
        assertEquals(3, p.getCurrentProgress());
    }
 
    @Test
    public void testResetGoalProgress_setsProgressToZero() {
        Player p = makePlayer(0, 0, null, 4, 5);
        p.resetGoalProgress();
        assertEquals(0, p.getCurrentProgress());
    }
 
    @Test
    public void testIsGoalMet_falseWhenProgressBelowTarget() {
        Player p = makePlayer(0, 0, null, 2, 5);
        assertFalse(p.isGoalMet());
    }
 
    @Test
    public void testIsGoalMet_trueWhenProgressEqualsTarget() {
        Player p = makePlayer(0, 0, null, 5, 5);
        assertTrue(p.isGoalMet());
    }
 
    @Test
    public void testIsGoalMet_trueWhenProgressExceedsTarget() {
        Player p = makePlayer(0, 0, null, 7, 5);
        assertTrue(p.isGoalMet());
    }
 
    @Test
    public void testIsGoalMet_falseAfterReset() {
        Player p = makePlayer(0, 0, null, 5, 5);
        assertTrue(p.isGoalMet());
        p.resetGoalProgress();
        assertFalse(p.isGoalMet());
    }
 
    @Test
    public void testIsGoalMet_trueAfterIncrementReachesTarget() {
        Player p = makePlayer(0, 0, null, 4, 5);
        assertFalse(p.isGoalMet());
        p.incrementGoalProgress();
        assertTrue(p.isGoalMet());
    }
 
    //  attemptQuestion()
 
    /** First attempt on a question registers it in the attempted-questions map. */
    @Test
    public void testAttemptQuestion_addsToAttemptedMap() {
        Player p = freshPlayer();
        Question q = makeQuestion("q-001");
        p.attemptQuestion(q);
        assertTrue(p.getAttemptedQuestions().containsKey("q-001"));
        assertEquals(1, (int) p.getAttemptedQuestions().get("q-001"));
    }
 
    /** Attempting the same question twice increments the count to 2. */
    @Test
    public void testAttemptQuestion_secondAttemptIncrementsCount() {
        Player p = freshPlayer();
        Question q = makeQuestion("q-002");
        p.attemptQuestion(q);
        p.attemptQuestion(q);
        assertEquals(2, (int) p.getAttemptedQuestions().get("q-002"));
    }
 
    /** attemptQuestion increments currentProgress. */
    @Test
    public void testAttemptQuestion_incrementsProgress() {
        Player p = freshPlayer();
        Question q = makeQuestion("q-003");
        p.attemptQuestion(q);
        assertEquals(1, p.getCurrentProgress());
    }
 
    /** attemptQuestion triggers updateStreak (first attempt → streak = 1). */
    @Test
    public void testAttemptQuestion_updatesStreak() {
        Player p = freshPlayer();
        Question q = makeQuestion("q-004");
        p.attemptQuestion(q);
        assertEquals(1, p.getCurrentStreak());
    }
 
    /** Attempting multiple distinct questions increments progress for each. */
    @Test
    public void testAttemptQuestion_multipleDistinctQuestions_progressAccumulates() {
        Player p = freshPlayer();
        p.attemptQuestion(makeQuestion("q-a"));
        p.attemptQuestion(makeQuestion("q-b"));
        p.attemptQuestion(makeQuestion("q-c"));
        assertEquals(3, p.getCurrentProgress());
        assertEquals(3, p.getAttemptedQuestions().size());
    }
 
    /** Attempting questions on consecutive days correctly builds streak. */
    @Test
    public void testAttemptQuestion_consecutiveDays_buildsStreak() {
        // Simulate yesterday's activity already recorded
        Player p = makePlayer(1, 1, LocalDate.now().minusDays(1), 0, 3);
        Question q = makeQuestion("q-005");
        p.attemptQuestion(q);
        assertEquals(2, p.getCurrentStreak());
    }
 
    /** Goal is met after enough attempts in one day. */
    @Test
    public void testAttemptQuestion_goalMetAfterEnoughAttempts() {
        Player p = makePlayer(0, 0, null, 0, 2); // goal = 2 questions/day
        p.attemptQuestion(makeQuestion("q-x"));
        assertFalse(p.isGoalMet()); // 1 of 2
        p.attemptQuestion(makeQuestion("q-y"));
        assertTrue(p.isGoalMet());  // 2 of 2
    }
 
    /** A streak broken before attemptQuestion is called resets to 1 inside the call. */
    @Test
    public void testAttemptQuestion_brokenStreakResetsInsideCall() {
        Player p = makePlayer(10, 10, LocalDate.now().minusDays(5), 0, 1);
        p.attemptQuestion(makeQuestion("q-006"));
        assertEquals(1, p.getCurrentStreak());
    }
    @Test
    public void testAttemptQuestion_sameQuestionThreeTimes_countBecomesThree() {
        Player p = freshPlayer();
        Question q = makeQuestion("q-007");
        p.attemptQuestion(q);
        p.attemptQuestion(q);
        p.attemptQuestion(q);
        assertEquals(3, (int) p.getAttemptedQuestions().get("q-007"));
    }
    @Test
    public void testAttemptQuestion_updatesLastActivityDateToToday() {
        Player p = freshPlayer();
        Question q = makeQuestion("q-008");
        p.attemptQuestion(q);
        assertEquals(LocalDate.now(), p.getLastActivityDate());
    }
}