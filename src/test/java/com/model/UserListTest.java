package com.model;

import com.interview_prep_mm.model.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Unit tests for {@link UserList}.
 * Covers add, remove, update, find, search, and singleton behavior.
 * Clears pre-loaded JSON data in setUp() for clean-slate testing.
 */
public class UserListTest {

    /*
     * AI-ASSISTED TEST CLASS — Reasoning Table
     * Tested by: William West
     *
     * +------------------------------------------------+--------------------------------------------------------------+
     * | Test | Reasoning |
     * +------------------------------------------------+--------------------------------------------------------------+
     * | testSingletonNotNull | singleton must always return a non-null instance |
     * | testSingletonReturnsSameInstance | repeated getInstance() calls must return same object |
     * | testAddUser | adding a user must increase list size by 1 |
     * | testAddUserNullIgnored | null user must not be added |
     * | testAddUserDuplicateIgnored | same user object added twice should only appear once |
     * | testAddMultipleUsers | list must support multiple distinct users |
     * | testRemoveUser | removing a user must decrease list size |
     * | testRemoveUserNotPresent | removing an absent user should not throw |
     * | testUpdateUserReplacesById | update must find-by-ID and replace |
     * | testUpdateUserNullIgnored | null user must not crash — silently ignored |
     * | testUpdateUserNotFoundDoesNothing | updating a user not in the list should not add it |
     * | testFindUserByUsernameFound | lookup by exact username |
     * | testFindUserByUsernameNotFound | missing username returns null |
     * | testFindUserByUsernameCaseSensitive | username lookup must be case-sensitive|
     * | testFindUserByEmailFound | lookup by email address |
     * | testFindUserByEmailNotFound | missing email returns null |
     * | testSearchUsersByUsername | partial username match returns results |
     * | testSearchUsersByEmail | email match returns results |
     * | testSearchUsersPartialMatch | partial email domain matches multiple users |
     * | testSearchUsersNoMatch | nonsense search returns empty list |
     * | testSearchUsersBothNull | null search terms return empty list |
     * | testGetUsersReturnsListReference | getter must return non-null reference |
     * +------------------------------------------------+--------------------------------------------------------------+
     */

    private UserList userList;
    private Player alice;
    private Player bob;

    @BeforeEach
    public void setUp() {
        TestHelper.resetAllSingletons();
        userList = UserList.getInstance();

        // Clear any users loaded from JSON so tests start clean
        userList.getUsers().clear();

        alice = new Player("u-alice", "alice", String.valueOf("alicepass".hashCode()),
                "alice@test.com", LocalDate.of(2000, 1, 1), AccountStatus.ACTIVE,
                LocalDate.now(), 0, 0, LocalDate.now(), 1, 0, null,
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());

        bob = new Player("u-bob", "bob", String.valueOf("bobpass".hashCode()),
                "bob@test.com", LocalDate.of(2001, 6, 15), AccountStatus.ACTIVE,
                LocalDate.now(), 0, 0, LocalDate.now(), 1, 0, null,
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }

    // ── Singleton ─────────────────────────────────────────────

    @Test
    public void testSingletonNotNull() {
        assertNotNull(userList);
    }

    @Test
    public void testSingletonReturnsSameInstance() {
        UserList second = UserList.getInstance();
        assertSame(userList, second);
    }

    // ── Add User ──────────────────────────────────────────────

    @Test
    public void testAddUser() {
        userList.addUser(alice);
        assertEquals(1, userList.getUsers().size());
    }

    @Test
    public void testAddUserNullIgnored() {
        userList.addUser(null);
        assertEquals(0, userList.getUsers().size());
    }

    @Test
    public void testAddUserDuplicateIgnored() {
        userList.addUser(alice);
        userList.addUser(alice);
        assertEquals(1, userList.getUsers().size());
    }

    @Test
    public void testAddMultipleUsers() {
        userList.addUser(alice);
        userList.addUser(bob);
        assertEquals(2, userList.getUsers().size());
    }

    // ── Remove User ───────────────────────────────────────────

    @Test
    public void testRemoveUser() {
        userList.addUser(alice);
        userList.removeUser(alice);
        assertTrue(userList.getUsers().isEmpty());
    }

    @Test
    public void testRemoveUserNotPresent() {
        userList.removeUser(alice); // should not throw
    }

    // ── Update User ───────────────────────────────────────────

    @Test
    public void testUpdateUserReplacesById() {
        userList.addUser(alice);
        Player updatedAlice = new Player("u-alice", "alice_updated",
                String.valueOf("newpass".hashCode()), "newalice@test.com",
                LocalDate.of(2000, 1, 1), AccountStatus.ACTIVE,
                LocalDate.now(), 5, 5, LocalDate.now(), 1, 0, null,
                new HashMap<>(), new ArrayList<>(), new ArrayList<>());
        userList.updateUser(updatedAlice);
        assertEquals("alice_updated", userList.getUsers().get(0).getUsername());
    }

    @Test
    public void testUpdateUserNullIgnored() {
        userList.addUser(alice);
        userList.updateUser(null); // this should not throw and should do nothing
        assertEquals(1, userList.getUsers().size());
        assertEquals("alice", userList.getUsers().get(0).getUsername());
    }

    @Test
    public void testUpdateUserNotFoundDoesNothing() {
        userList.addUser(alice);
        userList.updateUser(bob); // different ID, no match
        assertEquals(1, userList.getUsers().size());
        assertEquals("alice", userList.getUsers().get(0).getUsername());
    }

    // ── Find by Username ──────────────────────────────────────

    @Test
    public void testFindUserByUsernameFound() {
        userList.addUser(alice);
        userList.addUser(bob);
        User found = userList.findUserByUsername("bob");
        assertNotNull(found);
        assertEquals("bob", found.getUsername());
    }

    @Test
    public void testFindUserByUsernameNotFound() {
        userList.addUser(alice);
        assertNull(userList.findUserByUsername("charlie"));
    }

    @Test
    public void testFindUserByUsernameCaseSensitive() {
        userList.addUser(alice);
        assertNull(userList.findUserByUsername("Alice")); // case matters
    }

    // ── Find by Email ─────────────────────────────────────────

    @Test
    public void testFindUserByEmailFound() {
        userList.addUser(alice);
        User found = userList.findUserByEmail("alice@test.com");
        assertNotNull(found);
        assertEquals("alice@test.com", found.getEmail());
    }

    @Test
    public void testFindUserByEmailNotFound() {
        userList.addUser(alice);
        assertNull(userList.findUserByEmail("nobody@test.com"));
    }

    // ── Search Users ──────────────────────────────────────────

    @Test
    public void testSearchUsersByUsername() {
        userList.addUser(alice);
        userList.addUser(bob);
        ArrayList<User> results = userList.searchUsers("ali", null);
        assertEquals(1, results.size());
        assertEquals("alice", results.get(0).getUsername());
    }

    @Test
    public void testSearchUsersByEmail() {
        userList.addUser(alice);
        userList.addUser(bob);
        ArrayList<User> results = userList.searchUsers(null, "bob@test.com");
        assertEquals(1, results.size());
        assertEquals("bob", results.get(0).getUsername());
    }

    @Test
    public void testSearchUsersPartialMatch() {
        userList.addUser(alice);
        userList.addUser(bob);
        ArrayList<User> results = userList.searchUsers(null, "@test.com");
        assertEquals(2, results.size());
    }

    @Test
    public void testSearchUsersNoMatch() {
        userList.addUser(alice);
        ArrayList<User> results = userList.searchUsers("zzz", "zzz@none.com");
        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchUsersBothNull() {
        userList.addUser(alice);
        ArrayList<User> results = userList.searchUsers(null, null);
        assertTrue(results.isEmpty());
    }

    // ── getUsers ──────────────────────────────────────────────

    @Test
    public void testGetUsersReturnsListReference() {
        assertNotNull(userList.getUsers());
    }
}
