package com.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import com.interview_prep_mm.model.AccountStatus;
import com.interview_prep_mm.model.Contributor;
import com.interview_prep_mm.model.Facade;
import com.interview_prep_mm.model.PasswordHasher;
import com.interview_prep_mm.model.Player;
import com.interview_prep_mm.model.UserList;

/** Tests for salted PBKDF2 hashing, legacy upgrade on login, and guarded password reset. */
public class PasswordSecurityTest {

    private static Player player(String id, String name, String storedHash) {
        return new Player(id, name, storedHash, name + "@example.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(), 0, 0, LocalDate.now(), 3, 0,
                LocalDate.now().plusYears(1), new HashMap<>(), new ArrayList<>(), new ArrayList<>());
    }

    private static Contributor admin(String id, String name, String storedHash) {
        return new Contributor(id, name, storedHash, name + "@example.com", LocalDate.of(2000, 1, 1),
                AccountStatus.ACTIVE, LocalDate.now(), 0, 0, LocalDate.now(), 3, 0,
                LocalDate.now().plusYears(1), new HashMap<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), "APPROVED", null, "B.S.", true);
    }

    private static Facade freshFacade() {
        TestHelper.resetAllSingletons();
        Facade f = Facade.getInstance();
        f.initialize();
        UserList.getInstance().getUsers().clear();
        return f;
    }

    @Test
    public void hashFormatAndVerify() {
        String h = PasswordHasher.hash("s3cret!");
        String[] parts = h.split("\\$");
        assertEquals(4, parts.length);
        assertEquals("pbkdf2", parts[0]);
        assertTrue(Integer.parseInt(parts[1]) >= 210000);
        assertTrue(PasswordHasher.verify("s3cret!", h));
        assertFalse(PasswordHasher.verify("s3cret", h));
        assertFalse(PasswordHasher.needsUpgrade(h));
    }

    @Test
    public void saltsDiffer() {
        assertNotEquals(PasswordHasher.hash("same"), PasswordHasher.hash("same"));
    }

    @Test
    public void legacyHashStillVerifiesAndNeedsUpgrade() {
        String legacy = String.valueOf("warrior123".hashCode());
        assertTrue(PasswordHasher.verify("warrior123", legacy));
        assertFalse(PasswordHasher.verify("nope", legacy));
        assertTrue(PasswordHasher.needsUpgrade(legacy));
    }

    @Test
    public void garbageHashesRejected() {
        assertFalse(PasswordHasher.verify("x", null));
        assertFalse(PasswordHasher.verify(null, "pbkdf2$1$AA==$AA=="));
        assertFalse(PasswordHasher.verify("x", "pbkdf2$abc$AA==$AA=="));
        assertFalse(PasswordHasher.verify("x", "pbkdf2$210000$!!$!!"));
        assertFalse(PasswordHasher.verify("x", "something-else"));
    }

    @Test
    public void loginUpgradesLegacyHash() {
        Facade f = freshFacade();
        Player p = player("p1", "legacyUser", String.valueOf("oldpass".hashCode()));
        UserList.getInstance().addUser(p);

        assertNull(f.login("legacyUser", "wrong"));
        assertEquals(String.valueOf("oldpass".hashCode()), p.getPasswordHash());
        assertNotNull(f.login("legacyUser", "oldpass"));
        assertTrue(p.getPasswordHash().startsWith("pbkdf2$"));
        f.logout();
        assertNotNull(f.login("legacyUser", "oldpass"));
    }

    @Test
    public void resetRequiresCurrentPasswordWhenNotSignedIn() {
        Facade f = freshFacade();
        Player victim = player("v1", "victim", PasswordHasher.hash("original"));
        UserList.getInstance().addUser(victim);

        assertFalse(f.resetPassword("victim", null, "hacked"));
        assertFalse(f.resetPassword("victim", "guess", "hacked"));
        assertFalse(f.resetPassword("nobody", "x", "hacked"));
        assertTrue(victim.verifyPassword("original"));

        assertTrue(f.resetPassword("victim", "original", "changed1"));
        assertTrue(victim.verifyPassword("changed1"));
    }

    @Test
    public void nonAdminCannotResetAnotherUser() {
        Facade f = freshFacade();
        Player attacker = player("a1", "attacker", PasswordHasher.hash("apass"));
        Player victim = player("v1", "victim", PasswordHasher.hash("original"));
        UserList.getInstance().addUser(attacker);
        UserList.getInstance().addUser(victim);
        assertNotNull(f.login("attacker", "apass"));

        assertFalse(f.resetPassword("victim", null, "hacked"));
        assertFalse(f.resetPassword("victim", "wrong", "hacked"));
        assertTrue(victim.verifyPassword("original"));
    }

    @Test
    public void signedInUserStillNeedsOwnCurrentPassword() {
        Facade f = freshFacade();
        Player me = player("m1", "me", PasswordHasher.hash("mine"));
        UserList.getInstance().addUser(me);
        assertNotNull(f.login("me", "mine"));

        assertFalse(f.resetPassword("me", null, "new"));
        assertTrue(f.resetPassword("me", "mine", "new"));
        assertTrue(me.verifyPassword("new"));
    }

    @Test
    public void adminMayResetAnotherUser() {
        Facade f = freshFacade();
        Contributor boss = admin("b1", "boss", PasswordHasher.hash("bosspass"));
        Player victim = player("v1", "victim", PasswordHasher.hash("original"));
        UserList.getInstance().addUser(boss);
        UserList.getInstance().addUser(victim);
        assertNotNull(f.login("boss", "bosspass"));

        assertTrue(f.resetPassword("victim", null, "resetByAdmin"));
        assertTrue(victim.verifyPassword("resetByAdmin"));
    }
}
