package dev.nxnative.android;

/**
 * Local-only content/reward benefits derived from an authenticated global
 * progression snapshot.
 *
 * IMPORTANT: callers must obtain these fields from the canonical online
 * account service after authenticating its response. Never populate this
 * object from local save data. Even if a modified client fakes this object,
 * every resulting reward remains local-only and cannot mint world assets.
 */
public final class LocalProgressionBenefits {
    public enum GlobalProfession {
        NONE,
        BREAKER,
        SIGNALIST,
        GHOST,
        INTERFACE,
        MERCHANT,
        GLITCHED
    }

    private final int globalLevel;
    private final GlobalProfession profession;
    private final int bossCycleWins;
    private final int equipmentMasteryTier;

    private LocalProgressionBenefits(
            int globalLevel,
            GlobalProfession profession,
            int bossCycleWins,
            int equipmentMasteryTier) {
        this.globalLevel = globalLevel;
        this.profession = profession;
        this.bossCycleWins = bossCycleWins;
        this.equipmentMasteryTier = equipmentMasteryTier;
    }

    /**
     * Call only after verifying the canonical world's authenticated account
     * response. This class is a rule calculator, not a signature verifier.
     */
    public static LocalProgressionBenefits fromCanonicalWorldProfile(
            int globalLevel,
            GlobalProfession profession,
            int bossCycleWins,
            int equipmentMasteryTier) {
        if (globalLevel < 1 || globalLevel > 100) {
            throw new IllegalArgumentException("global level must be between 1 and 100");
        }
        if (profession == null) {
            throw new IllegalArgumentException("profession is required");
        }
        if (bossCycleWins < 0 || equipmentMasteryTier < 0 || equipmentMasteryTier > 10) {
            throw new IllegalArgumentException("invalid world progression values");
        }
        return new LocalProgressionBenefits(
                globalLevel, profession, bossCycleWins, equipmentMasteryTier);
    }

    public static LocalProgressionBenefits starter() {
        return fromCanonicalWorldProfile(1, GlobalProfession.NONE, 0, 0);
    }

    public int getGlobalLevel() { return globalLevel; }
    public GlobalProfession getProfession() { return profession; }
    public int getBossCycleWins() { return bossCycleWins; }
    public int getEquipmentMasteryTier() { return equipmentMasteryTier; }

    /**
     * Local daily work increases slowly with global level, capped at +40%.
     * Local CRED remains in the local save and has no bridge to World CRED.
     */
    public int getLocalCredPerCycle() {
        int bonus = 0;
        if (globalLevel >= 10) bonus += 2;
        if (globalLevel >= 25) bonus += 2;
        if (globalLevel >= 50) bonus += 2;
        if (globalLevel >= 80) bonus += 2;
        return LocalIdleEconomy.LOCAL_CRED_PER_CYCLE + bonus;
    }

    /** Ordinary local material yields rise by at most four units per cycle. */
    public int getLocalResourceAmount(int baseAmount) {
        if (baseAmount < 0) throw new IllegalArgumentException("base amount must not be negative");
        int bonus = 0;
        if (globalLevel >= 10) bonus++;
        if (globalLevel >= 25) bonus++;
        if (globalLevel >= 50) bonus++;
        if (globalLevel >= 80) bonus++;
        return Math.addExact(baseAmount, bonus);
    }

    /** Gear mastery unlocks local recipe/decoration tiers, not copied gear stats. */
    public int getLocalBlueprintTier() {
        return Math.min(4, equipmentMasteryTier);
    }

    public boolean hasBossMemoryResearch() {
        return bossCycleWins >= 1;
    }

    /** A single 24-hour job slot remains; progression unlocks job choices only. */
    public boolean isJobUnlocked(LocalIdleEconomy.JobType job) {
        if (job == null) return false;
        switch (job) {
            case SALVAGE_RUN:
            case ROOFTOP_GARDEN:
            case NEIGHBORHOOD_COURIER:
                return true;
            case MERCHANT_CARAVAN:
                return profession == GlobalProfession.MERCHANT && globalLevel >= 10;
            case NIGHT_RELIC_SURVEY:
                return profession == GlobalProfession.GHOST && globalLevel >= 10;
            case SIGNAL_CALIBRATION:
                return profession == GlobalProfession.SIGNALIST && globalLevel >= 10;
            case MECH_WORKSHOP:
                return profession == GlobalProfession.BREAKER && globalLevel >= 20;
            case GLASSHOUSE_RESEARCH:
                return profession == GlobalProfession.INTERFACE && globalLevel >= 20;
            case ANOMALY_STUDY:
                return profession == GlobalProfession.GLITCHED && globalLevel >= 20;
            case BOSS_MEMORY_RESEARCH:
                return bossCycleWins >= 1;
            default:
                return false;
        }
    }

    public int getUnlockedJobCount() {
        int count = 0;
        for (LocalIdleEconomy.JobType job : LocalIdleEconomy.JobType.values()) {
            if (isJobUnlocked(job)) count++;
        }
        return count;
    }

    /** Local progression may unlock content, but may never mint world assets. */
    public boolean canMintWorldAsset() { return false; }
    public boolean canCreateWorldCRED() { return false; }
    public boolean canCreateTradeableWorldItem() { return false; }
}
