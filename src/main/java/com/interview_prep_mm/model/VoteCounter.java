package com.interview_prep_mm.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 
 * @author Jordan Chen
 */

public class VoteCounter {

    // username -> -1 or +1
    private final HashMap<String, Integer> votesByUsername = new HashMap<>();

    private int upvotes;
    private int downvotes;
    private int score;

    private final int downvoteThreshold;

    public VoteCounter(int downvoteThreshold) {
        if (downvoteThreshold < 1) throw new IllegalArgumentException("threshold must be >= 1");
        this.downvoteThreshold = downvoteThreshold;
    }

    public int getScore() { return score; }
    public int getUpvotes() { return upvotes; }
    public int getDownvotes() { return downvotes; }

    public int getUserVote(String username) {
        if (username == null || username.isBlank()) return 0;
        return votesByUsername.getOrDefault(username, 0);
    }

    public Map<String, Integer> getVotesByUsername() {
        return Collections.unmodifiableMap(new HashMap<>(votesByUsername));
    }

    public boolean isOverDownvoteThreshold() {
        return downvotes >= downvoteThreshold;
    }

    /**
     * voteValue must be +1 (upvote) or -1 (downvote).
     * Clicking the same vote again toggles it off.
     */
    public VoteResult vote(String username, int voteValue) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username must be non-empty");
        }
        if (voteValue != 1 && voteValue != -1) {
            throw new IllegalArgumentException("voteValue must be +1 or -1");
        }

        int oldVote = votesByUsername.getOrDefault(username, 0);
        int newVote;

        if (oldVote == voteValue) {
            // toggle off
            newVote = 0;
            votesByUsername.remove(username);
        } else {
            newVote = voteValue;
            votesByUsername.put(username, voteValue);
        }

        applyDelta(oldVote, newVote);

        return new VoteResult(oldVote, newVote, score, upvotes, downvotes, isOverDownvoteThreshold());
    }

    private void applyDelta(int oldVote, int newVote) {
        if (oldVote == 1) upvotes--;
        else if (oldVote == -1) downvotes--;

        if (newVote == 1) upvotes++;
        else if (newVote == -1) downvotes++;

        score = upvotes - downvotes;
    }

    // For loading from JSON
    public void loadVotes(Map<String, Integer> loadedVotes) {
        votesByUsername.clear();
        if (loadedVotes != null) {
            for (var e : loadedVotes.entrySet()) {
                String user = e.getKey();
                Integer v = e.getValue();
                if (user == null || user.isBlank() || v == null) continue;
                if (v == 1 || v == -1) votesByUsername.put(user, v);
            }
        }
        recompute();
    }

    public void recompute() {
        int ups = 0, downs = 0;
        for (int v : votesByUsername.values()) {
            if (v == 1) ups++;
            else if (v == -1) downs++;
        }
        upvotes = ups;
        downvotes = downs;
        score = ups - downs;
    }

    public static final class VoteResult {
        private final int previousVote;
        private final int currentVote;
        private final int score;
        private final int upvotes;
        private final int downvotes;
        private final boolean reachedDownvoteThreshold;

        public VoteResult(int previousVote, int currentVote, int score, int upvotes, int downvotes, boolean reached) {
            this.previousVote = previousVote;
            this.currentVote = currentVote;
            this.score = score;
            this.upvotes = upvotes;
            this.downvotes = downvotes;
            this.reachedDownvoteThreshold = reached;
        }

        public int getPreviousVote() { return previousVote; }
        public int getCurrentVote() { return currentVote; }
        public int getScore() { return score; }
        public int getUpvotes() { return upvotes; }
        public int getDownvotes() { return downvotes; }
        public boolean reachedDownvoteThreshold() { return reachedDownvoteThreshold; }
    }
}