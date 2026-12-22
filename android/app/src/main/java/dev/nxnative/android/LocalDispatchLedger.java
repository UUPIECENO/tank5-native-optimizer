package dev.nxnative.android;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Account-level local dispatch ledger.
 *
 * The ledger is stored only inside AndroidLocalSaveVault. It is deliberately
 * not exportable and cannot create World CRED, ICP, NFTs or online assets.
 * Offline time cannot be made absolutely trusted; this class detects a
 * backwards wall-clock change and fails closed, while the encrypted save
 * reduces ordinary file editing. Server-authoritative time is required for
 * any future transferable value.
 */
public final class LocalDispatchLedger {
    private static final int FORMAT_VERSION = 1;
    private static final byte[] MAGIC = new byte[] {'N', 'E', 'D', 'I', 'S', 'P', '0', '1'};
    private static final int MAX_BALANCE = 100_000_000;

    private LocalIdleEconomy.State cycle = new LocalIdleEconomy.State();
    private long lastObservedEpochMs;
    private int localCred;
    private final int[] materials = new int[LocalIdleEconomy.Resource.values().length];
    private long revision;

    public static final class TapOutcome {
        private final boolean blockedByClockRollback;
        private final boolean started;
        private final boolean claimed;
        private final long remainingMs;
        private final int credGranted;
        private final LocalIdleEconomy.Resource resourceGranted;
        private final int resourceAmount;

        private TapOutcome(boolean blockedByClockRollback, boolean started, boolean claimed,
                           long remainingMs, int credGranted,
                           LocalIdleEconomy.Resource resourceGranted, int resourceAmount) {
            this.blockedByClockRollback = blockedByClockRollback;
            this.started = started;
            this.claimed = claimed;
            this.remainingMs = remainingMs;
            this.credGranted = credGranted;
            this.resourceGranted = resourceGranted;
            this.resourceAmount = resourceAmount;
        }

        public boolean isBlockedByClockRollback() { return blockedByClockRollback; }
        public boolean isStarted() { return started; }
        public boolean isClaimed() { return claimed; }
        public long getRemainingMs() { return remainingMs; }
        public int getCredGranted() { return credGranted; }
        public LocalIdleEconomy.Resource getResourceGranted() { return resourceGranted; }
        public int getResourceAmount() { return resourceAmount; }
    }

    public TapOutcome tap(LocalIdleEconomy.JobType nextJob, long nowEpochMs,
                          LocalProgressionBenefits benefits) {
        if (nextJob == null || benefits == null || nowEpochMs < 0L) {
            throw new IllegalArgumentException("job, benefits and a valid time are required");
        }
        if (lastObservedEpochMs > 0L && nowEpochMs < lastObservedEpochMs) {
            return new TapOutcome(true, false, false,
                    remainingMs(nowEpochMs), 0, LocalIdleEconomy.Resource.NONE, 0);
        }

        LocalIdleEconomy.Result result = LocalIdleEconomy.tap(cycle, nextJob, nowEpochMs, benefits);

        // Stage every operation that can fail before changing the ledger. A
        // rejected reward must leave the cycle, balances, clock and revision
        // byte-for-byte unchanged.
        long nextRevision = Math.addExact(revision, 1L);
        int credGranted = result.getLocalCredGranted();
        int nextLocalCred = credGranted > 0
                ? checkedAdd(localCred, credGranted) : localCred;
        LocalIdleEconomy.Resource resource = result.getResourceGranted();
        int resourceAmount = result.getResourceAmount();
        int resourceIndex = -1;
        int nextMaterialAmount = 0;
        if (resource != null && resource != LocalIdleEconomy.Resource.NONE && resourceAmount > 0) {
            resourceIndex = resource.ordinal();
            nextMaterialAmount = checkedAdd(materials[resourceIndex], resourceAmount);
        }
        long nextLastObservedEpochMs = Math.max(lastObservedEpochMs, nowEpochMs);

        cycle = result.getNextState();
        localCred = nextLocalCred;
        if (resourceIndex >= 0) materials[resourceIndex] = nextMaterialAmount;
        lastObservedEpochMs = nextLastObservedEpochMs;
        revision = nextRevision;
        return new TapOutcome(false, result.isStarted(), result.isClaimed(),
                result.getRemainingMs(), credGranted, resource, resourceAmount);
    }

    public long remainingMs(long nowEpochMs) {
        if (!cycle.isActive()) return 0L;
        if (nowEpochMs < lastObservedEpochMs || nowEpochMs < cycle.getCycleStartedAtMs()) {
            return LocalIdleEconomy.CYCLE_DURATION_MS;
        }
        long elapsed = nowEpochMs - cycle.getCycleStartedAtMs();
        return elapsed >= LocalIdleEconomy.CYCLE_DURATION_MS
                ? 0L : LocalIdleEconomy.CYCLE_DURATION_MS - elapsed;
    }

    public boolean isActive() { return cycle.isActive(); }
    public LocalIdleEconomy.JobType getActiveJob() { return cycle.getActiveJob(); }
    public long getCycleStartedAtMs() { return cycle.getCycleStartedAtMs(); }
    public long getLastObservedEpochMs() { return lastObservedEpochMs; }
    public int getLocalCred() { return localCred; }
    public long getRevision() { return revision; }

    public int getMaterial(LocalIdleEconomy.Resource resource) {
        if (resource == null) throw new IllegalArgumentException("resource is required");
        return materials[resource.ordinal()];
    }

    public byte[] encode() {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.write(MAGIC);
            out.writeInt(FORMAT_VERSION);
            out.writeLong(revision);
            out.writeBoolean(cycle.isActive());
            out.writeLong(cycle.getCycleStartedAtMs());
            out.writeInt(cycle.isActive() ? cycle.getActiveJob().ordinal() : -1);
            out.writeLong(lastObservedEpochMs);
            out.writeInt(localCred);
            out.writeInt(materials.length);
            for (int material : materials) out.writeInt(material);
            out.flush();
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException("Unable to encode local dispatch ledger", impossible);
        }
    }

    public static LocalDispatchLedger decode(byte[] encoded) {
        if (encoded == null || encoded.length < 8 + 4 + 8 + 1 + 8 + 4 + 8 + 4 + 4) {
            throw new IllegalArgumentException("local dispatch save is incomplete");
        }
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(encoded));
            byte[] magic = new byte[MAGIC.length];
            in.readFully(magic);
            if (!Arrays.equals(magic, MAGIC)) throw new IllegalArgumentException("local dispatch format mismatch");
            if (in.readInt() != FORMAT_VERSION) throw new IllegalArgumentException("unsupported local dispatch version");

            LocalDispatchLedger ledger = new LocalDispatchLedger();
            ledger.revision = in.readLong();
            boolean active = in.readBoolean();
            long startedAt = in.readLong();
            int jobOrdinal = in.readInt();
            ledger.lastObservedEpochMs = in.readLong();
            ledger.localCred = in.readInt();
            int count = in.readInt();

            if (ledger.revision < 0L || ledger.lastObservedEpochMs < 0L
                    || ledger.localCred < 0 || ledger.localCred > MAX_BALANCE
                    || count != ledger.materials.length) {
                throw new IllegalArgumentException("local dispatch save contains invalid values");
            }
            if (active && ledger.lastObservedEpochMs < startedAt) {
                throw new IllegalArgumentException("local dispatch clock fields are inconsistent");
            }
            LocalIdleEconomy.JobType activeJob = null;
            if (active) {
                LocalIdleEconomy.JobType[] jobs = LocalIdleEconomy.JobType.values();
                if (jobOrdinal < 0 || jobOrdinal >= jobs.length) {
                    throw new IllegalArgumentException("local dispatch job is invalid");
                }
                activeJob = jobs[jobOrdinal];
            } else if (jobOrdinal != -1 || startedAt != 0L) {
                throw new IllegalArgumentException("inactive dispatch state contains a job");
            }
            ledger.cycle = LocalIdleEconomy.State.restore(active, startedAt, activeJob);
            for (int i = 0; i < count; i++) {
                int amount = in.readInt();
                if (amount < 0 || amount > MAX_BALANCE) {
                    throw new IllegalArgumentException("local dispatch material amount is invalid");
                }
                ledger.materials[i] = amount;
            }
            if (in.available() != 0) throw new IllegalArgumentException("local dispatch save has trailing data");
            return ledger;
        } catch (IOException failure) {
            throw new IllegalArgumentException("local dispatch save cannot be decoded", failure);
        }
    }

    private static int checkedAdd(int current, int value) {
        if (value < 0 || current > MAX_BALANCE - value) {
            throw new IllegalStateException("local dispatch balance reached its safety cap");
        }
        return current + value;
    }
}
