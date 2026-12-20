package dev.nxnative.android;

/**
 * Local-only idle job reward calculator.
 *
 * This model intentionally produces non-transferable LOCAL CRED and common
 * local resources only. Its output must never mint an ICP asset, World CRED,
 * tradeable item, NFT, or online-world entitlement.
 *
 * This is a game simulation, not cryptocurrency mining and not a background
 * worker. The game calculates elapsed time when the player returns.
 */
public final class LocalIdleEconomy {
    public static final long MAX_HOURS_PER_CLAIM = 4L;
    public static final long ROLLING_DAY_MS = 24L * 60L * 60L * 1000L;
    public static final int MAX_LOCAL_CRED_PER_ROLLING_DAY = 48;
    public static final int MAX_ACTIVE_LOCAL_JOBS = 2;

    public enum JobType {
        SALVAGE_RUN(9, Resource.SCRAP, 1),
        ROOFTOP_GARDEN(6, Resource.HERB, 1),
        NEIGHBORHOOD_COURIER(12, Resource.NONE, 0);

        private final int credPerHour;
        private final Resource resource;
        private final int resourcePerHour;

        JobType(int credPerHour, Resource resource, int resourcePerHour) {
            this.credPerHour = credPerHour;
            this.resource = resource;
            this.resourcePerHour = resourcePerHour;
        }
    }

    public enum Resource {
        NONE,
        SCRAP,
        HERB
    }

    public static final class State {
        private final long lastClaimEpochMs;
        private final long rollingWindowStartEpochMs;
        private final int localCredEarnedInWindow;

        public State(long lastClaimEpochMs, long rollingWindowStartEpochMs,
                     int localCredEarnedInWindow) {
            if (lastClaimEpochMs < 0L || rollingWindowStartEpochMs < 0L) {
                throw new IllegalArgumentException("timestamps must not be negative");
            }
            if (localCredEarnedInWindow < 0) {
                throw new IllegalArgumentException("earned CRED must not be negative");
            }
            this.lastClaimEpochMs = lastClaimEpochMs;
            this.rollingWindowStartEpochMs = rollingWindowStartEpochMs;
            this.localCredEarnedInWindow = localCredEarnedInWindow;
        }

        public long getLastClaimEpochMs() { return lastClaimEpochMs; }
        public long getRollingWindowStartEpochMs() { return rollingWindowStartEpochMs; }
        public int getLocalCredEarnedInWindow() { return localCredEarnedInWindow; }
    }

    public static final class Result {
        private final State nextState;
        private final int localCredGranted;
        private final int commonResourceGranted;
        private final Resource resource;
        private final long simulatedHours;
        private final boolean clockMovedBackwards;

        private Result(State nextState, int localCredGranted, int commonResourceGranted,
                       Resource resource, long simulatedHours, boolean clockMovedBackwards) {
            this.nextState = nextState;
            this.localCredGranted = localCredGranted;
            this.commonResourceGranted = commonResourceGranted;
            this.resource = resource;
            this.simulatedHours = simulatedHours;
            this.clockMovedBackwards = clockMovedBackwards;
        }

        public State getNextState() { return nextState; }
        public int getLocalCredGranted() { return localCredGranted; }
        public int getCommonResourceGranted() { return commonResourceGranted; }
        public Resource getResource() { return resource; }
        public long getSimulatedHours() { return simulatedHours; }
        public boolean isClockMovedBackwards() { return clockMovedBackwards; }

        /** Guard for code that might be tempted to export this reward. */
        public boolean isExportable() { return false; }
        public boolean canBeTraded() { return false; }
        public boolean canBeRedeemedForICP() { return false; }
    }

    private LocalIdleEconomy() {}

    public static Result claim(State state, JobType job, long nowEpochMs) {
        if (state == null || job == null) {
            throw new IllegalArgumentException("state and job are required");
        }
        if (nowEpochMs < 0L) {
            throw new IllegalArgumentException("nowEpochMs must not be negative");
        }

        if (nowEpochMs < state.lastClaimEpochMs) {
            return new Result(state, 0, 0, Resource.NONE, 0L, true);
        }

        long elapsedMs = nowEpochMs - state.lastClaimEpochMs;
        long simulatedHours = Math.min(elapsedMs / (60L * 60L * 1000L),
                MAX_HOURS_PER_CLAIM);

        boolean rollingWindowExpired =
                nowEpochMs - state.rollingWindowStartEpochMs >= ROLLING_DAY_MS;
        long windowStart = rollingWindowExpired
                ? nowEpochMs : state.rollingWindowStartEpochMs;
        int earnedSoFar = rollingWindowExpired
                ? 0 : state.localCredEarnedInWindow;

        int desiredCred = (int) (simulatedHours * job.credPerHour);
        int remainingDailyCap = Math.max(0,
                MAX_LOCAL_CRED_PER_ROLLING_DAY - earnedSoFar);
        int grantedCred = Math.min(desiredCred, remainingDailyCap);

        int resources = simulatedHours == 0L
                ? 0 : (int) (simulatedHours * job.resourcePerHour);

        State next = new State(nowEpochMs, windowStart,
                earnedSoFar + grantedCred);
        return new Result(next, grantedCred, resources, job.resource,
                simulatedHours, false);
    }
}
