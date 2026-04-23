package com.interview_prep_mm.model;
import java.io.File;
import java.util.ArrayList;
/**
 * @author Phoenix Toon
 */
public class UserList {

    private static UserList instance;
    
    private ArrayList<User> users;

    private UserList() {
        users = DataLoader.getUsers();
    }

    public static UserList getInstance() {
        if (instance == null) {
            instance = new UserList();
        }
        return instance;
    }

    public void addUser(User user) {
        if (user != null && !users.contains(user)) {
            users.add(user);
        }
    }

    public void removeUser(User user) {
        users.remove(user);
    }

    public void updateUser(User user) {
        replaceUserById(user);
    }

    public User findUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public User findUserByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }
        return null;
    }

    public ArrayList<User> searchUsers(String username, String email) {
        ArrayList<User> results = new ArrayList<>();
        for (User user : users) {
            if ((username != null && user.getUsername().contains(username)) ||
                (email != null && user.getEmail().contains(email))) {
                results.add(user);
            }
        }
        return results;
    }

    public boolean promoteUser(User actingUser, Player player, File resume, String degree) {
        if (!canManageUsers(actingUser) || player == null) {
            return false;
        }
        if (player.getAccountStatus() == AccountStatus.BANNED) {
            return false;
        }

        Contributor promoted = new Contributor(
                player.getUserId(),
                player.getUsername(),
                player.getPasswordHash(),
                player.getEmail(),
                player.getDateOfBirth(),
                AccountStatus.ACTIVE,
                player.getCreatedAt(),
                player.getCurrentStreak(),
                player.getLongestStreak(),
                player.getLastActivityDate(),
                player.getQuestionsPerDay(),
                player.getCurrentProgress(),
                player.getGoalDate(),
                player.getAttemptedQuestions(),
                player.getSolutions(),
                player.getBookmarkedQuestions(),
                new ArrayList<>(),
                "APPROVED",
                resume,
                degree,
                player.isAdmin());
        return replaceUserById(promoted);
    }

    public boolean demoteUser(User actingUser, Contributor contributor) {
        if (!canManageUsers(actingUser) || contributor == null || isSelf(actingUser, contributor)) {
            return false;
        }

        Player demoted = new Player(
                contributor.getUserId(),
                contributor.getUsername(),
                contributor.getPasswordHash(),
                contributor.getEmail(),
                contributor.getDateOfBirth(),
                contributor.getAccountStatus(),
                contributor.getCreatedAt(),
                contributor.getCurrentStreak(),
                contributor.getLongestStreak(),
                contributor.getLastActivityDate(),
                contributor.getQuestionsPerDay(),
                contributor.getCurrentProgress(),
                contributor.getGoalDate(),
                contributor.getAttemptedQuestions(),
                contributor.getSolutions(),
                contributor.getBookmarkedQuestions());
        demoted.setAdmin(contributor.isAdmin());
        return replaceUserById(demoted);
    }

    public boolean suspendUser(User actingUser, User targetUser) {
        if (!canManageUsers(actingUser) || targetUser == null || isSelf(actingUser, targetUser)) {
            return false;
        }
        if (targetUser.getAccountStatus() == AccountStatus.BANNED) {
            return false;
        }
        targetUser.setAccountStatus(AccountStatus.SUSPENDED);
        return true;
    }

    public boolean banUser(User actingUser, User targetUser) {
        if (!canManageUsers(actingUser) || targetUser == null || isSelf(actingUser, targetUser)) {
            return false;
        }
        targetUser.setAccountStatus(AccountStatus.BANNED);
        return true;
    }

    public boolean reactivateUser(User actingUser, User targetUser) {
        if (!canManageUsers(actingUser) || targetUser == null) {
            return false;
        }
        targetUser.setAccountStatus(AccountStatus.ACTIVE);
        return true;
    }

    public boolean grantAdmin(User actingUser, User targetUser) {
        if (!canManageUsers(actingUser) || targetUser == null || isSelf(actingUser, targetUser)) {
            return false;
        }
        if (targetUser.getAccountStatus() == AccountStatus.BANNED) {
            return false;
        }
        targetUser.setAdmin(true);
        return true;
    }

    public boolean revokeAdmin(User actingUser, User targetUser) {
        if (!canManageUsers(actingUser) || targetUser == null || isSelf(actingUser, targetUser)) {
            return false;
        }
        if (!targetUser.isAdmin()) {
            return false;
        }
        if (countAdmins() <= 1) {
            return false;
        }
        targetUser.setAdmin(false);
        return true;
    }

    private boolean canManageUsers(User actingUser) {
        return actingUser != null && actingUser.isAdmin();
    }

    private boolean isSelf(User actingUser, User targetUser) {
        return actingUser != null
                && targetUser != null
                && actingUser.getUserId() != null
                && actingUser.getUserId().equals(targetUser.getUserId());
    }

    private int countAdmins() {
        int count = 0;
        for (User user : users) {
            if (user.isAdmin()) {
                count++;
            }
        }
        return count;
    }

    private boolean replaceUserById(User replacement) {
        if (replacement == null || replacement.getUserId() == null) {
            return false;
        }
        for (int i = 0; i < users.size(); i++) {
            User existing = users.get(i);
            if (existing != null && replacement.getUserId().equals(existing.getUserId())) {
                users.set(i, replacement);
                return true;
            }
        }
        return false;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void saveUsers() {
        DataWriter.saveUsers(users);
    }
}