package dev.nxnative.android;

/**
 * Presentation/domain model for Eclipse Junction's boss-cycle sanctuary.
 *
 * This is NOT an online authority. Production PvP and sanctuary transitions
 * must be verified by the world service / ICP canister. The Android client
 * may only display authoritative snapshots received from that service.
 */
public final class EclipseJunctionWorldState {
    public enum BossPhase {
        RECONSTITUTING,
        ALIVE,
        DEFEATED
    }

    public enum Zone {
        REFIRE_SCRAPYARD,
        UNMOORED_QUARTER,
        UNCLAIMED_MARKET,
        OUTER_STREETS,
        BOSS_CORE,
        RESIDENTIAL_INTERIOR
    }

    private final String bossCycleId;
    private final BossPhase bossPhase;
    private final long revision;

    public EclipseJunctionWorldState(String bossCycleId, BossPhase bossPhase, long revision) {
        if (bossCycleId == null || bossCycleId.trim().isEmpty()) {
            throw new IllegalArgumentException("bossCycleId must not be empty");
        }
        if (bossPhase == null) {
            throw new IllegalArgumentException("bossPhase must not be null");
        }
        if (revision < 0L) {
            throw new IllegalArgumentException("revision must not be negative");
        }
        this.bossCycleId = bossCycleId;
        this.bossPhase = bossPhase;
        this.revision = revision;
    }

    public String getBossCycleId() {
        return bossCycleId;
    }

    public BossPhase getBossPhase() {
        return bossPhase;
    }

    public long getRevision() {
        return revision;
    }

    /**
     * The scrapyard is the only sanctuary. It is protected while the boss is
     * reconstituting or alive, and becomes PvP when the boss is defeated.
     */
    public boolean isRefireScrapyardSafe() {
        return bossPhase != BossPhase.DEFEATED;
    }

    public boolean isSafeZone(Zone zone) {
        return zone == Zone.REFIRE_SCRAPYARD && isRefireScrapyardSafe();
    }

    /**
     * Marked boss challengers cannot use the sanctuary to escape retaliation.
     */
    public boolean canEnterRefireScrapyard(boolean bossProvokerMarked) {
        return isRefireScrapyardSafe() && !bossProvokerMarked;
    }

    /**
     * Accept only newer snapshots from the authoritative world service.
     * The caller must verify the service/certificate before calling this.
     */
    public EclipseJunctionWorldState withAuthoritativeSnapshot(
            String incomingCycleId, BossPhase incomingPhase, long incomingRevision) {
        if (incomingRevision <= revision) {
            throw new IllegalArgumentException("stale or duplicate world revision");
        }
        if (incomingCycleId == null || incomingCycleId.trim().isEmpty()) {
            throw new IllegalArgumentException("incomingCycleId must not be empty");
        }
        if (incomingPhase == null) {
            throw new IllegalArgumentException("incomingPhase must not be null");
        }
        return new EclipseJunctionWorldState(incomingCycleId, incomingPhase, incomingRevision);
    }
}
