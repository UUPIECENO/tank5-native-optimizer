package dev.nxnative.android;

/**
 * One-tap 24-hour local work cycle.
 *
 * First tap starts one selected job. After 24 hours, the next tap claims one
 * cycle and immediately starts the next one. Missing several days never banks
 * multiple cycles. Results are local-only and non-transferable.
 */
public final class LocalIdleEconomy {
    public static final long CYCLE_DURATION_MS = 24L * 60L * 60L * 1000L;
    public static final int LOCAL_CRED_PER_CYCLE = 20;

    public enum Resource {
        NONE, SCRAP, HERB, COURIER_STAMP, DATA_SHARD, RELIC_DUST,
        MECH_PART, BIO_SAMPLE, ANOMALY_FRAGMENT, MEMORY_ECHO
    }

    public enum JobType {
        SALVAGE_RUN(Resource.SCRAP, 4),
        ROOFTOP_GARDEN(Resource.HERB, 4),
        NEIGHBORHOOD_COURIER(Resource.COURIER_STAMP, 2),
        MERCHANT_CARAVAN(Resource.COURIER_STAMP, 5),
        NIGHT_RELIC_SURVEY(Resource.RELIC_DUST, 2),
        SIGNAL_CALIBRATION(Resource.DATA_SHARD, 3),
        MECH_WORKSHOP(Resource.MECH_PART, 5),
        GLASSHOUSE_RESEARCH(Resource.BIO_SAMPLE, 5),
        ANOMALY_STUDY(Resource.ANOMALY_FRAGMENT, 1),
        BOSS_MEMORY_RESEARCH(Resource.MEMORY_ECHO, 2);

        private final Resource resource;
        private final int resourcePerCycle;

        JobType(Resource resource, int resourcePerCycle) {
            this.resource = resource;
            this.resourcePerCycle = resourcePerCycle;
        }
    }

    /** One account-level local cycle, not one cycle per character. */
    public static final class State {
        private final boolean active;
        private final long cycleStartedAtMs;
        private final JobType activeJob;

        public State() {
            this(false, 0L, null);
        }

        private State(boolean active, long cycleStartedAtMs, JobType activeJob) {
            if (cycleStartedAtMs < 0L) {
                throw new IllegalArgumentException("cycle start must not be negative");
            }
            if (active && activeJob == null) {
                throw new IllegalArgumentException("active job is required");
            }
            this.active = active;
            this.cycleStartedAtMs = cycleStartedAtMs;
            this.activeJob = activeJob;
        }

        public boolean isActive() { return active; }
        public long getCycleStartedAtMs() { return cycleStartedAtMs; }
        public JobType getActiveJob() { return activeJob; }

        /** Restore only after decoding an authenticated local save envelope. */
        public static State restore(boolean active, long cycleStartedAtMs, JobType activeJob) {
            if (!active) {
                if (cycleStartedAtMs != 0L || activeJob != null) {
                    throw new IllegalArgumentException("inactive cycle must not contain job data");
                }
                return new State(false, 0L, null);
            }
            if (cycleStartedAtMs < 0L || activeJob == null) {
                throw new IllegalArgumentException("active cycle requires a valid start and job");
            }
            return new State(true, cycleStartedAtMs, activeJob);
        }
    }

    public static final class Result {
        private final State nextState;
        private final boolean started;
        private final boolean claimed;
        private final boolean clockMovedBackwards;
        private final long remainingMs;
        private final int localCredGranted;
        private final Resource resourceGranted;
        private final int resourceAmount;

        private Result(State nextState, boolean started, boolean claimed,
                       boolean clockMovedBackwards, long remainingMs,
                       int localCredGranted, Resource resourceGranted, int resourceAmount) {
            this.nextState = nextState;
            this.started = started;
            this.claimed = claimed;
            this.clockMovedBackwards = clockMovedBackwards;
            this.remainingMs = remainingMs;
            this.localCredGranted = localCredGranted;
            this.resourceGranted = resourceGranted;
            this.resourceAmount = resourceAmount;
        }

        public State getNextState() { return nextState; }
        public boolean isStarted() { return started; }
        public boolean isClaimed() { return claimed; }
        public boolean isClockMovedBackwards() { return clockMovedBackwards; }
        public long getRemainingMs() { return remainingMs; }
        public int getLocalCredGranted() { return localCredGranted; }
        public Resource getResourceGranted() { return resourceGranted; }
        public int getResourceAmount() { return resourceAmount; }
        public boolean isExportable() { return false; }
        public boolean canBeTraded() { return false; }
        public boolean canBeRedeemedForICP() { return false; }
    }

    private LocalIdleEconomy() {}

    public static Result tap(State state, JobType selectedJob, long nowEpochMs) {
        return tap(state, selectedJob, nowEpochMs, LocalProgressionBenefits.starter());
    }

    /**
     * First tap starts the 24-hour cycle. At/after 24 hours it grants exactly
     * one completed cycle and starts the next cycle. Benefits must originate
     * from the authenticated canonical global profile, not local save values.
     */
    public static Result tap(State state, JobType selectedJob, long nowEpochMs,
                             LocalProgressionBenefits benefits) {
        if (state == null || selectedJob == null || benefits == null) {
            throw new IllegalArgumentException("state, selected job and benefits are required");
        }
        if (nowEpochMs < 0L) {
            throw new IllegalArgumentException("time must not be negative");
        }
        if (!benefits.isJobUnlocked(selectedJob)) {
            throw new IllegalArgumentException("job is not unlocked by canonical progression");
        }

        if (!state.active) {
            State next = new State(true, nowEpochMs, selectedJob);
            return result(next, true, false, false, CYCLE_DURATION_MS,
                    0, Resource.NONE, 0);
        }

        if (nowEpochMs < state.cycleStartedAtMs) {
            return result(state, false, false, true, CYCLE_DURATION_MS,
                    0, Resource.NONE, 0);
        }

        long elapsed = nowEpochMs - state.cycleStartedAtMs;
        if (elapsed < CYCLE_DURATION_MS) {
            return result(state, false, false, false,
                    CYCLE_DURATION_MS - elapsed, 0, Resource.NONE, 0);
        }

        // Never bank missed cycles: even after several days, pay only once.
        JobType completedJob = state.activeJob;
        int resourceAmount = benefits.getLocalResourceAmount(
                completedJob.resourcePerCycle);
        State next = new State(true, nowEpochMs, selectedJob);
        return result(next, true, true, false, CYCLE_DURATION_MS,
                benefits.getLocalCredPerCycle(), completedJob.resource, resourceAmount);
    }

    private static Result result(State state, boolean started, boolean claimed,
                                 boolean clockMovedBackwards, long remaining,
                                 int cred, Resource resource, int quantity) {
        return new Result(state, started, claimed, clockMovedBackwards,
                remaining, cred, resource, quantity);
    }
}
