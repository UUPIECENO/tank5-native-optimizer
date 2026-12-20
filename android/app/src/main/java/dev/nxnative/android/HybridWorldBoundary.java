package dev.nxnative.android;

/**
 * Explicit separation between local/offline progression and the canonical
 * online world. Local save files are untrusted and cannot mint global assets.
 */
public final class HybridWorldBoundary {
    public enum DataDomain {
        LOCAL_ONLY,
        ACCOUNT_COSMETIC,
        WORLD_CANONICAL
    }

    public enum DataType {
        LOCAL_CRED,
        LOCAL_COMMON_MATERIAL,
        LOCAL_EQUIPMENT,
        LOCAL_STORY_DISCOVERY,
        NON_TRADEABLE_TITLE,
        COSMETIC_PREFERENCE,
        WORLD_CRED,
        TRADEABLE_EQUIPMENT,
        BOSS_REWARD_ASSET,
        WORLD_HOUSING_ENTITLEMENT
    }

    private HybridWorldBoundary() {}

    public static DataDomain domainOf(DataType type) {
        if (type == null) throw new IllegalArgumentException("type is required");
        switch (type) {
            case LOCAL_CRED:
            case LOCAL_COMMON_MATERIAL:
            case LOCAL_EQUIPMENT:
            case LOCAL_STORY_DISCOVERY:
                return DataDomain.LOCAL_ONLY;
            case NON_TRADEABLE_TITLE:
            case COSMETIC_PREFERENCE:
                return DataDomain.ACCOUNT_COSMETIC;
            case WORLD_CRED:
            case TRADEABLE_EQUIPMENT:
            case BOSS_REWARD_ASSET:
            case WORLD_HOUSING_ENTITLEMENT:
                return DataDomain.WORLD_CANONICAL;
            default:
                throw new IllegalStateException("Unhandled data type: " + type);
        }
    }

    /**
     * Local save data is not trusted as evidence for a valuable online asset.
     * Only non-economic display/profile data may be copied to an account.
     */
    public static boolean maySyncFromLocal(DataType type) {
        // The only local-to-account sync accepted is a cosmetic preference.
        // Titles, discoveries, currency, inventory, gear and rewards must be
        // earned by the canonical account/world service, never by local saves.
        return type == DataType.COSMETIC_PREFERENCE;
    }

    public static boolean mayMintWorldAssetFromLocal(DataType type) {
        return false;
    }

    public static boolean mayConvertLocalCredToWorldCred() {
        return false;
    }

    public static boolean mayTradeLocalCred() {
        return false;
    }

    public static boolean mayRedeemLocalCredForICP() {
        return false;
    }

    public static boolean requiresCanonicalWorldService(DataType type) {
        return domainOf(type) == DataDomain.WORLD_CANONICAL;
    }
}
