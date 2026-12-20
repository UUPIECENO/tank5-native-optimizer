package dev.nxnative.android;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * World-progression reducer for the six original city-lord Boss NPCs.
 *
 * This is a deterministic domain model, NOT a global authority or signature
 * verifier. Production callers must verify a canonical guild-siege result or
 * hidden-area quest receipt from the world service / ICP canister before
 * invoking these methods. Never feed it local-save claims as world events.
 */
public final class CityLordExileProgression {
    public enum City {
        RAINPORT(
                "rainport", "雨港市", "深潮巨匣",
                "潮汐向量引擎", "沉潮鑄造巷"),
        IRONWAKE(
                "ironwake", "鐵潮城", "熔爐君王",
                "熔心裝甲爐", "黑爐熔核室"),
        CROWNMIST(
                "crownmist", "冠霧城", "天衡監理體",
                "稜鏡指揮矩陣", "未登錄鏡像塔"),
        GLASSGARDEN(
                "glassgarden", "玻璃庭市", "無日女王",
                "共生增殖網", "夜生根庭"),
        ASHENWAKE(
                "ashenwake", "灰潮城", "疫巢守母",
                "群巢醫療協定", "封存醫療堡"),
        NULLSIGNAL(
                "nullsignal", "失訊城", "回聲編譯者",
                "回聲遞迴核心", "零訊反相站");

        private final String id;
        private final String displayName;
        private final String lordBossName;
        private final String technologyName;
        private final String hiddenRegionName;

        City(String id, String displayName, String lordBossName,
             String technologyName, String hiddenRegionName) {
            this.id = id;
            this.displayName = displayName;
            this.lordBossName = lordBossName;
            this.technologyName = technologyName;
            this.hiddenRegionName = hiddenRegionName;
        }

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public String getLordBossName() { return lordBossName; }
        public String getTechnologyName() { return technologyName; }
        public String getHiddenRegionName() { return hiddenRegionName; }
    }

    public enum ExileResult {
        FIRST_EXILE_RECORDED,
        DUPLICATE_EVENT_IGNORED,
        CITY_LORD_ALREADY_EXILED
    }

    public enum CentralBossTier {
        ZEROHEART_BASE,
        ZEROHEART_ADAPTED,
        ZEROHEART_AUGMENTED,
        ZEROHEART_SINGULARITY
    }

    public static final class ExileRecord {
        private final City city;
        private final String siegeMatchId;
        private final String winningGuildId;
        private final long worldRevision;

        private ExileRecord(City city, String siegeMatchId,
                            String winningGuildId, long worldRevision) {
            this.city = city;
            this.siegeMatchId = siegeMatchId;
            this.winningGuildId = winningGuildId;
            this.worldRevision = worldRevision;
        }

        public City getCity() { return city; }
        public String getSiegeMatchId() { return siegeMatchId; }
        public String getWinningGuildId() { return winningGuildId; }
        public long getWorldRevision() { return worldRevision; }
    }

    private final String worldId;
    private final EnumMap<City, ExileRecord> exiles = new EnumMap<>(City.class);
    private final Map<String, ExileRecord> siegeEvents = new HashMap<>();
    private final EnumSet<City> countermeasures = EnumSet.noneOf(City.class);
    private final Map<String, City> countermeasureEvents = new HashMap<>();
    private long revision;

    public CityLordExileProgression(String worldId) {
        this.worldId = requireId(worldId, "worldId");
    }

    /**
     * Record the first successful guild siege of a city's original Boss NPC.
     * Call ONLY after the authoritative world service has verified:
     * 1) the match belongs to this world;
     * 2) the three siege phases were valid;
     * 3) the guild defeated the city-lord Boss NPC in the final phase; and
     * 4) this is the world's first such conquest of that city.
     *
     * The first valid event permanently exiles that Lord to Zeroheart
     * Dominion, integrates one unique city technology module into ZEROHEART,
     * and unlocks that city's hidden central-city region. Replaying the same
     * event is idempotent. Recapturing the city later never grants another
     * module or hidden region.
     */
    public ExileResult applyFirstSiegeExile(
            String eventWorldId, City city, String siegeMatchId,
            String winningGuildId, long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String matchId = requireId(siegeMatchId, "siegeMatchId");
        String guildId = requireId(winningGuildId, "winningGuildId");
        if (eventWorldRevision < 1L) {
            throw new IllegalArgumentException("event revision must be positive");
        }

        ExileRecord replay = siegeEvents.get(matchId);
        if (replay != null) {
            if (replay.getCity() != city
                    || !replay.getWinningGuildId().equals(guildId)) {
                throw new IllegalArgumentException("siege match id was reused with conflicting data");
            }
            return ExileResult.DUPLICATE_EVENT_IGNORED;
        }

        if (exiles.containsKey(city)) {
            return ExileResult.CITY_LORD_ALREADY_EXILED;
        }
        requireNewerRevision(eventWorldRevision);

        ExileRecord record = new ExileRecord(city, matchId, guildId, eventWorldRevision);
        exiles.put(city, record);
        siegeEvents.put(matchId, record);
        revision = eventWorldRevision;
        return ExileResult.FIRST_EXILE_RECORDED;
    }

    /**
     * Complete a hidden-region countermeasure using a verified canonical
     * quest receipt. The technology remains historically integrated into
     * ZEROHEART; this only suppresses its corresponding effect in the final
     * boss encounter. This is counterplay, not a rewind of the city conquest.
     *
     * @return true only when a new countermeasure was applied.
     */
    public boolean applyHiddenAreaCountermeasure(
            String eventWorldId, City city, String questEventId,
            long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String eventId = requireId(questEventId, "questEventId");
        if (eventWorldRevision < 1L) {
            throw new IllegalArgumentException("event revision must be positive");
        }

        City replayCity = countermeasureEvents.get(eventId);
        if (replayCity != null) {
            if (replayCity != city) {
                throw new IllegalArgumentException("quest event id was reused for another city");
            }
            return false;
        }
        if (!exiles.containsKey(city)) {
            throw new IllegalStateException("hidden region is still sealed");
        }
        if (countermeasures.contains(city)) return false;
        requireNewerRevision(eventWorldRevision);

        countermeasures.add(city);
        countermeasureEvents.put(eventId, city);
        revision = eventWorldRevision;
        return true;
    }

    public String getWorldId() { return worldId; }
    public long getRevision() { return revision; }
    public int getExiledLordCount() { return exiles.size(); }
    public int getIntegratedTechnologyCount() { return exiles.size(); }
    public int getUnlockedHiddenRegionCount() { return exiles.size(); }
    public int getCompletedCountermeasureCount() { return countermeasures.size(); }

    public boolean isLordExiled(City city) {
        return city != null && exiles.containsKey(city);
    }

    /** Exile is not death: the original Boss NPC remains alive in the central city. */
    public boolean isExiledLordAlive(City city) {
        return isLordExiled(city);
    }

    public boolean isHiddenRegionUnlocked(City city) {
        return isLordExiled(city);
    }

    /** True means the city's technology has been installed in ZEROHEART's core. */
    public boolean isTechnologyIntegrated(City city) {
        return isLordExiled(city);
    }

    /** A countermeasure suppresses the module only for the final boss encounter. */
    public boolean isTechnologyActiveInFinalFight(City city) {
        return isTechnologyIntegrated(city) && !countermeasures.contains(city);
    }

    public boolean hasCompletedCountermeasure(City city) {
        return city != null && countermeasures.contains(city);
    }

    public ExileRecord getExileRecord(City city) {
        return city == null ? null : exiles.get(city);
    }

    public Map<City, ExileRecord> getExileRecords() {
        EnumMap<City, ExileRecord> snapshot = new EnumMap<>(City.class);
        snapshot.putAll(exiles);
        return Collections.unmodifiableMap(snapshot);
    }

    public int getActiveFinalFightTechnologyCount() {
        int count = 0;
        for (City city : City.values()) {
            if (isTechnologyActiveInFinalFight(city)) count++;
        }
        return count;
    }

    public boolean canEnterZeroheartCoreChamber() {
        return exiles.size() == City.values().length;
    }

    public CentralBossTier getCentralBossTier() {
        int upgrades = getActiveFinalFightTechnologyCount();
        if (upgrades == 0) return CentralBossTier.ZEROHEART_BASE;
        if (upgrades <= 2) return CentralBossTier.ZEROHEART_ADAPTED;
        if (upgrades <= 4) return CentralBossTier.ZEROHEART_AUGMENTED;
        return CentralBossTier.ZEROHEART_SINGULARITY;
    }

    private void requireWorld(String incomingWorldId) {
        String id = requireId(incomingWorldId, "eventWorldId");
        if (!worldId.equals(id)) {
            throw new IllegalArgumentException("event belongs to a different world");
        }
    }

    private void requireNewerRevision(long incomingRevision) {
        if (incomingRevision <= revision) {
            throw new IllegalArgumentException("stale or duplicate world revision");
        }
    }

    private static String requireId(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        return value;
    }
}
