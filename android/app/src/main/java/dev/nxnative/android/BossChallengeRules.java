package dev.nxnative.android;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Pure rules for the Eclipse Junction public boss challenge.
 * This client-side model is for testing and presentation only; the online
 * match/world service must authoritatively validate all attacks and deaths.
 */
public final class BossChallengeRules {
    public static final long POST_BOSS_HUNT_WINDOW_MS = 180_000L;

    private BossChallengeRules() {}

    public static final class Challenge {
        private final String bossCycleId;
        private final String firstAttackerId;
        private final Set<String> markedProvokerIds;
        private final long markExpiresAtMs;
        private final boolean closed;

        private Challenge(
                String bossCycleId,
                String firstAttackerId,
                Set<String> markedProvokerIds,
                long markExpiresAtMs,
                boolean closed) {
            this.bossCycleId = bossCycleId;
            this.firstAttackerId = firstAttackerId;
            this.markedProvokerIds = Collections.unmodifiableSet(new HashSet<>(markedProvokerIds));
            this.markExpiresAtMs = markExpiresAtMs;
            this.closed = closed;
        }

        public static Challenge start(String bossCycleId) {
            if (bossCycleId == null || bossCycleId.trim().isEmpty()) {
                throw new IllegalArgumentException("bossCycleId must not be empty");
            }
            return new Challenge(bossCycleId, null, Collections.<String>emptySet(), Long.MAX_VALUE, false);
        }

        public String getBossCycleId() {
            return bossCycleId;
        }

        public String getFirstAttackerId() {
            return firstAttackerId;
        }

        public Set<String> getMarkedProvokerIds() {
            return markedProvokerIds;
        }

        public long getMarkExpiresAtMs() {
            return markExpiresAtMs;
        }

        public boolean isClosed() {
            return closed;
        }

        public boolean isMarked(String playerId, long nowMs) {
            return !closed && playerId != null && markedProvokerIds.contains(playerId)
                    && nowMs <= markExpiresAtMs;
        }

        public Challenge recordBossDamage(String playerId, EclipseJunctionWorldState.BossPhase phase) {
            if (closed) {
                throw new IllegalStateException("boss challenge is closed");
            }
            if (phase != EclipseJunctionWorldState.BossPhase.ALIVE) {
                throw new IllegalStateException("boss cannot be attacked outside ALIVE phase");
            }
            if (playerId == null || playerId.trim().isEmpty()) {
                throw new IllegalArgumentException("playerId must not be empty");
            }
            Set<String> next = new HashSet<>(markedProvokerIds);
            next.add(playerId);
            String first = firstAttackerId == null ? playerId : firstAttackerId;
            return new Challenge(bossCycleId, first, next, Long.MAX_VALUE, false);
        }

        /**
         * When the boss is defeated, all marked attackers remain huntable for
         * a short public loot-contest window, then the marks expire.
         */
        public Challenge closeAfterBossDefeat(long nowMs) {
            if (nowMs < 0L) throw new IllegalArgumentException("nowMs must not be negative");
            return new Challenge(
                    bossCycleId,
                    firstAttackerId,
                    markedProvokerIds,
                    nowMs + POST_BOSS_HUNT_WINDOW_MS,
                    true);
        }

        public boolean isMarkedDuringPostBossWindow(String playerId, long nowMs) {
            return playerId != null && markedProvokerIds.contains(playerId)
                    && closed && nowMs <= markExpiresAtMs;
        }

        public Challenge clearExpired(long nowMs) {
            if (!closed || nowMs <= markExpiresAtMs) return this;
            return new Challenge(
                    bossCycleId, firstAttackerId, Collections.<String>emptySet(), nowMs, true);
        }
    }

    /**
     * In Eclipse Junction every zone outside the active Refire Scrapyard
     * sanctuary is open PvP. The boss-provoker mark additionally allows
     * attacks against same-city allies and prevents marked players from
     * entering the sanctuary while the mark is active.
     */
    public static boolean mayAttackInEclipseJunction(
            String attackerId,
            String defenderId,
            EclipseJunctionWorldState.Zone attackerZone,
            EclipseJunctionWorldState.Zone defenderZone,
            EclipseJunctionWorldState world,
            boolean defenderMarkedProvoker,
            long nowMs) {
        if (attackerId == null || defenderId == null || attackerId.equals(defenderId)) return false;
        if (attackerZone == null || defenderZone == null || world == null) return false;

        boolean attackerSafe = world.isSafeZone(attackerZone);
        boolean defenderSafe = world.isSafeZone(defenderZone);
        if (attackerSafe || defenderSafe) {
            // A marked provoker is not allowed in the sanctuary, so sanctuary
            // protection cannot be used to evade the public challenge.
            return false;
        }
        // Outside the one active sanctuary, the neutral city is open PvP.
        // The explicit marker is retained for bounty UI and cross-faction
        // challenge tracking, including same-city participants.
        return true;
    }

    public static boolean mayEnterSanctuary(
            EclipseJunctionWorldState world,
            boolean bossProvokerMarked) {
        return world != null && world.canEnterRefireScrapyard(bossProvokerMarked);
    }
}
