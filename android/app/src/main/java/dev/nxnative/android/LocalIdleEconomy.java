package dev.nxnative.android;

/**
 * Local-only idle job reward calculator.
 *
 * One account-wide local wallet can run at most two offline jobs. Results are
 * non-transferable LOCAL CRED and common local resources only. They must never
 * mint World CRED, an ICP asset, a tradeable item, NFT or online entitlement.
 *
 * This simulates elapsed job time when the player returns. It does not keep a
 * background worker alive and does not mine cryptocurrency.
 */
public final class LocalIdleEconomy {
    public static final long MAX_HOURS_PER_CLAIM = 4L;
    public static final long ROLLING_DAY_MS = 24L * 60L * 60L * 1000L;
    public static final int MAX_LOCAL_CRED_PER_ROLLING_DAY = 48;
    public static final int MAX_ACTIVE_LOCAL_JOBS = 2;

    public enum Resource {
        NONE,
        SCRAP,
        HERB
    }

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

    /** One account-level state; do not create one wallet per local character. */
    public static final class State {
        private final long lastClaimEpochMs;
        private final long rollingWindowStartEpochMs;
        private final int localCredEarnedInWindow;
        private final long fractionalElapsedMs;

        public State(long lastClaimEpochMs, long rollingWindowStartEpochMs,
                     int localCredEarnedInWindow) {
            this(lastClaimEpochMs, rollingWindowStartEpochMs, localCredEarnedInWindow, 0L);
        }

        public State(long lastClaimEpochMs, long rollingWindowStartEpochMs,
                     int localCredEarnedInWindow, long fractionalElapsedMs) {
            if (lastClaimEpochMs < 0L || rollingWindowStartEpochMs < 0L) {
                throw new IllegalArgumentException("timestamps must not be negative");
            }
            if (localCredEarnedInWindow < 0) {
                throw new IllegalArgumentException("earned CRED must not be negative");
            }
            if (fractionalElapsedMs < 0L || fractionalElapsedMs >= 60L * 60L * 1000L) {
                throw new IllegalArgumentException("fractional elapsed time must be under one hour");
            }
            this.lastClaimEpochMs = lastClaimEpochMs;
            this.rollingWindowStartEpochMs = rollingWindowStartEpochMs;
            this.localCredEarnedInWindow = localCredEarnedInWindow;
            this.fractionalElapsedMs = fractionalElapsedMs;
        }

        public long getLastClaimEpochMs() { return lastClaimEpochMs; }
        public long getRollingWindowStartEpochMs() { return rollingWindowStartEpochMs; }
        public int getLocalCredEarnedInWindow() { return localCredEarnedInWindow; }
        public long getFractionalElapsedMs() { return fractionalElapsedMs; }
    }

    public static final class Result {
        private final State nextState;
        private final int localCredGranted;
        private final int[] resourceGranted;
        private final long simulatedHours;
        private final boolean clockMovedBackwards;

        private Result(State nextState, int localCredGranted, int[] resourceGranted,
                       long simulatedHours, boolean clockMovedBackwards) {
            this.nextState = nextState;
            this.localCredGranted = localCredGranted;
            this.resourceGranted = resourceGranted.clone();
            this.simulatedHours = simulatedHours;
            this.clockMovedBackwards = clockMovedBackwards;
        }

        public State getNextState() { return nextState; }
        public int getLocalCredGranted() { return localCredGranted; }
        public int getCommonResourceGranted(Resource resource) {
            if (resource == null) throw new IllegalArgumentException("resource is required");
            return resourceGranted[resource.ordinal()];
        }
        public long getSimulatedHours() { return simulatedHours; }
        public boolean isClockMovedBackwards() { return clockMovedBackwards; }
        public boolean isExportable() { return false; }
        public boolean canBeTraded() { return false; }
        public boolean canBeRedeemedForICP() { return false; }
    }

    private LocalIdleEconomy() {}

    public static boolean canAssignAnotherJob(int currentActiveJobs) {
        if (currentActiveJobs < 0 || currentActiveJobs > MAX_ACTIVE_LOCAL_JOBS) {
            throw new IllegalArgumentException("active job count is outside valid range");
        }
        return currentActiveJobs < MAX_ACTIVE_LOCAL_JOBS;
    }

    public static Result claim(State state, JobType job, long nowEpochMs) {
        if (job == null) throw new IllegalArgumentException("job is required");
        return claimJobs(state, new JobType[]{job}, nowEpochMs);
    }

    public static Result claimJobs(State state, JobType[] activeJobs, long nowEpochMs) {
        if (state == null || activeJobs == null || activeJobs.length == 0) {
            throw new IllegalArgumentException("state and at least one active job are required");
        }
        if (activeJobs.length > MAX_ACTIVE_LOCAL_JOBS) {
            throw new IllegalArgumentException("too many active local jobs");
        }
        for (JobType job : activeJobs) {
            if (job == null) throw new IllegalArgumentException("job entries must not be null");
        }
        if (nowEpochMs < 0L) {
            throw new IllegalArgumentException("nowEpochMs must not be negative");
        }

        if (nowEpochMs < state.lastClaimEpochMs) {
            return new Result(state, 0, new int[Resource.values().length], 0L, true);
        }

        long oneHourMs = 60L * 60L * 1000L;
        long elapsedMs = nowEpochMs - state.lastClaimEpochMs;
        long totalElapsedMs = elapsedMs + state.fractionalElapsedMs;
        long simulatedHours = Math.min(totalElapsedMs / oneHourMs,
                MAX_HOURS_PER_CLAIM);
        // Preserve only the sub-hour remainder. Whole hours above the four-hour
        // per-claim ceiling are deliberately discarded rather than banked.

        boolean rollingWindowExpired =
                nowEpochMs - state.rollingWindowStartEpochMs >= ROLLING_DAY_MS;
        long windowStart = rollingWindowExpired
                ? nowEpochMs : state.rollingWindowStartEpochMs;
        int earnedSoFar = rollingWindowExpired
                ? 0 : state.localCredEarnedInWindow;

        int desiredCred = 0;
        int[] resources = new int[Resource.values().length];
        for (JobType job : activeJobs) {
            desiredCred += (int) (simulatedHours * job.credPerHour);
            if (job.resource != Resource.NONE) {
                resources[job.resource.ordinal()] +=
                        (int) (simulatedHours * job.resourcePerHour);
            }
        }

        int remainingDailyCap = Math.max(0,
                MAX_LOCAL_CRED_PER_ROLLING_DAY - earnedSoFar);
        int grantedCred = Math.min(desiredCred, remainingDailyCap);

        long fractionalRemainderMs = totalElapsedMs % oneHourMs;
        State next = new State(nowEpochMs, windowStart,
                earnedSoFar + grantedCred, fractionalRemainderMs);
        return new Result(next, grantedCred, resources, simulatedHours, false);
    }
}
