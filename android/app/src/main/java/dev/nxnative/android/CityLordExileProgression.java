package dev.nxnative.android;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * World-progression reducer for the six original city-lord Boss NPCs.
 *
 * This is a deterministic domain model, NOT an online authority or signature
 * verifier. Production callers must verify canonical siege results, guild
 * faction membership, eligibility snapshots and quest receipts from the world
 * service / ICP canister before invoking these methods. Never feed local-save
 * claims as authoritative global events.
 */
public final class CityLordExileProgression {
    public enum City {
        RAINPORT("rainport", "雨港市", "深潮巨匣",
                "潮汐向量引擎", "沉潮鑄造巷"),
        IRONWAKE("ironwake", "鐵潮城", "熔爐君王",
                "熔心裝甲爐", "黑爐熔核室"),
        CROWNMIST("crownmist", "冠霧城", "天衡監理體",
                "稜鏡指揮矩陣", "未登錄鏡像塔"),
        GLASSGARDEN("glassgarden", "玻璃庭市", "無日女王",
                "共生增殖網", "夜生根庭"),
        ASHENWAKE("ashenwake", "灰潮城", "疫巢守母",
                "群巢醫療協定", "封存醫療堡"),
        NULLSIGNAL("nullsignal", "失訊城", "回聲編譯者",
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

    public enum GuildFaction {
        SIX_CITY,
        GLITCHED
    }

    public enum CityLordStatus {
        CITY_LORD_BOSS_AT_HOME,
        EXILED_AT_ZEROHEART,
        FIGHTING_ALONGSIDE_GLITCHED,
        RETURNED_AS_CITY_LORD_BOSS
    }

    public enum ReclaimResult {
        CITY_RECLAIMED,
        DUPLICATE_EVENT_IGNORED
    }

    public enum CounterSiegeCloseResult {
        LORD_WITHDREW_TO_ZEROHEART,
        DUPLICATE_EVENT_IGNORED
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

    /** Active battle record: the original Lord appears as an allied Boss NPC. */
    public static final class CounterSiegeBattleRecord {
        private final City city;
        private final String battleId;
        private final String attackingGlitchedGuildId;
        private final String originalLordBossName;
        private final long worldRevision;

        private CounterSiegeBattleRecord(City city, String battleId,
                                         String attackingGlitchedGuildId,
                                         String originalLordBossName,
                                         long worldRevision) {
            this.city = city;
            this.battleId = battleId;
            this.attackingGlitchedGuildId = attackingGlitchedGuildId;
            this.originalLordBossName = originalLordBossName;
            this.worldRevision = worldRevision;
        }

        public City getCity() { return city; }
        public String getBattleId() { return battleId; }
        public String getAttackingGlitchedGuildId() { return attackingGlitchedGuildId; }
        public String getOriginalLordBossName() { return originalLordBossName; }
        public long getWorldRevision() { return worldRevision; }
        public boolean isOriginalLordOnGlitchedSide() { return true; }
        public boolean isOriginalLordPlayerControlled() { return false; }
    }

    public static final class CounterSiegeRecord {
        private final City city;
        private final String battleId;
        private final String victoriousGlitchedGuildId;
        private final String returnedLordBossName;
        private final long worldRevision;

        private CounterSiegeRecord(City city, String battleId,
                                   String victoriousGlitchedGuildId,
                                   String returnedLordBossName,
                                   long worldRevision) {
            this.city = city;
            this.battleId = battleId;
            this.victoriousGlitchedGuildId = victoriousGlitchedGuildId;
            this.returnedLordBossName = returnedLordBossName;
            this.worldRevision = worldRevision;
        }

        public City getCity() { return city; }
        public String getBattleId() { return battleId; }
        public String getVictoriousGlitchedGuildId() { return victoriousGlitchedGuildId; }
        public String getReturnedLordBossName() { return returnedLordBossName; }
        public long getWorldRevision() { return worldRevision; }
        public boolean didOriginalLordReturnAsBoss() { return true; }
    }

    /**
     * One canonical daily distribution result. Every eligible Glitched faction
     * account receives exactly perAccountShareCred, regardless of guild or siege
     * participation. Integer remainder carries forward for that city.
     */
    public static final class RevenueDistribution {
        private final City city;
        private final String eventId;
        private final String eligibilitySnapshotId;
        private final int eligibleGlitchedAccounts;
        private final long rawNetDistributableCred;
        private final long availableIncludingCarryCred;
        private final long perAccountShareCred;
        private final long distributedCred;
        private final long retainedRemainderCred;
        private final long worldRevision;

        private RevenueDistribution(City city, String eventId, String eligibilitySnapshotId,
                                     int eligibleGlitchedAccounts, long rawNetDistributableCred,
                                     long availableIncludingCarryCred, long perAccountShareCred,
                                     long distributedCred, long retainedRemainderCred,
                                     long worldRevision) {
            this.city = city;
            this.eventId = eventId;
            this.eligibilitySnapshotId = eligibilitySnapshotId;
            this.eligibleGlitchedAccounts = eligibleGlitchedAccounts;
            this.rawNetDistributableCred = rawNetDistributableCred;
            this.availableIncludingCarryCred = availableIncludingCarryCred;
            this.perAccountShareCred = perAccountShareCred;
            this.distributedCred = distributedCred;
            this.retainedRemainderCred = retainedRemainderCred;
            this.worldRevision = worldRevision;
        }

        public City getCity() { return city; }
        public String getEventId() { return eventId; }
        public String getEligibilitySnapshotId() { return eligibilitySnapshotId; }
        public int getEligibleGlitchedAccounts() { return eligibleGlitchedAccounts; }
        public long getRawNetDistributableCred() { return rawNetDistributableCred; }
        public long getAvailableIncludingCarryCred() { return availableIncludingCarryCred; }
        public long getPerAccountShareCred() { return perAccountShareCred; }
        public long getDistributedCred() { return distributedCred; }
        public long getRetainedRemainderCred() { return retainedRemainderCred; }
        public long getWorldRevision() { return worldRevision; }
    }

    private final String worldId;
    private final EnumMap<City, ExileRecord> exiles = new EnumMap<>(City.class);
    private final Map<String, ExileRecord> siegeEvents = new HashMap<>();
    private final EnumMap<City, CounterSiegeBattleRecord> activeCounterSieges =
            new EnumMap<>(City.class);
    private final Map<String, CounterSiegeBattleRecord> counterSiegeBattleEvents =
            new HashMap<>();
    private final EnumMap<City, CounterSiegeRecord> reclamations = new EnumMap<>(City.class);
    private final Map<String, CounterSiegeRecord> reclaimEvents = new HashMap<>();
    private final EnumSet<City> countermeasures = EnumSet.noneOf(City.class);
    private final Map<String, City> countermeasureEvents = new HashMap<>();
    private final EnumMap<City, Long> retainedRevenueRemainders = new EnumMap<>(City.class);
    private final Map<String, RevenueDistribution> revenueDistributions = new HashMap<>();
    private final Map<String, String> revenueEventFingerprints = new HashMap<>();
    private long revision;

    public CityLordExileProgression(String worldId) {
        this.worldId = requireId(worldId, "worldId");
    }

    /**
     * The first successful guild siege exiles the original city-lord Boss NPC
     * to ZEROHEART, transfers that city's unique technology module to ZEROHEART,
     * and opens the city's hidden central-city region. Six unique exiles are
     * required before the Glitched faction guild counter-siege mode unlocks.
     */
    public ExileResult applyFirstSiegeExile(
            String eventWorldId, City city, String siegeMatchId,
            String winningGuildId, long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String matchId = requireId(siegeMatchId, "siegeMatchId");
        String guildId = requireId(winningGuildId, "winningGuildId");
        requirePositiveRevision(eventWorldRevision);

        ExileRecord replay = siegeEvents.get(matchId);
        if (replay != null) {
            if (replay.getCity() != city
                    || !replay.getWinningGuildId().equals(guildId)) {
                throw new IllegalArgumentException("siege match id was reused with conflicting data");
            }
            return ExileResult.DUPLICATE_EVENT_IGNORED;
        }
        requireNewerRevision(eventWorldRevision);
        if (exiles.containsKey(city)) return ExileResult.CITY_LORD_ALREADY_EXILED;

        ExileRecord record = new ExileRecord(city, matchId, guildId, eventWorldRevision);
        exiles.put(city, record);
        siegeEvents.put(matchId, record);
        revision = eventWorldRevision;
        return ExileResult.FIRST_EXILE_RECORDED;
    }

    /** Guild mode unlocks only after all six original city-lord Boss NPCs have fled. */
    public boolean isGlitchedGuildModeUnlocked() {
        return exiles.size() == City.values().length;
    }

    public boolean canStartGlitchedCounterSiege(City city) {
        return isGlitchedGuildModeUnlocked()
                && city != null
                && exiles.containsKey(city)
                && !reclamations.containsKey(city)
                && !activeCounterSieges.containsKey(city);
    }

    /**
     * Start a counter-siege. The city's original Boss NPC physically joins the
     * battle on the Glitched faction's side as an allied, non-player-controlled
     * Boss NPC. This must be driven by a verified world-service siege-start event.
     */
    public CounterSiegeBattleRecord beginGlitchedCounterSiege(
            String eventWorldId, City city, String battleId,
            String attackingGuildId, GuildFaction attackingGuildFaction,
            long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String id = requireId(battleId, "battleId");
        String guildId = requireId(attackingGuildId, "attackingGuildId");
        requirePositiveRevision(eventWorldRevision);
        if (attackingGuildFaction != GuildFaction.GLITCHED) {
            throw new IllegalArgumentException("only a Glitched guild can start a counter-siege");
        }
        if (!isGlitchedGuildModeUnlocked()) {
            throw new IllegalStateException("all six city lords must flee before guild counter-siege mode");
        }
        CounterSiegeBattleRecord replay = counterSiegeBattleEvents.get(id);
        if (replay != null) {
            if (replay.getCity() != city
                    || !replay.getAttackingGlitchedGuildId().equals(guildId)) {
                throw new IllegalArgumentException("battle id was reused with conflicting data");
            }
            return replay;
        }
        if (!exiles.containsKey(city)) {
            throw new IllegalStateException("this city's original Lord has not fled");
        }
        if (reclamations.containsKey(city)) {
            throw new IllegalStateException("this city has already returned to its original Lord");
        }
        if (activeCounterSieges.containsKey(city)) {
            throw new IllegalStateException("a counter-siege is already active in this city");
        }
        requireNewerRevision(eventWorldRevision);

        CounterSiegeBattleRecord battle = new CounterSiegeBattleRecord(
                city, id, guildId, city.getLordBossName(), eventWorldRevision);
        activeCounterSieges.put(city, battle);
        counterSiegeBattleEvents.put(id, battle);
        revision = eventWorldRevision;
        return battle;
    }

    /**
     * Close a failed/aborted counter-siege. The original Lord withdraws with the
     * Glitched side to ZEROHEART and can join a later verified attempt.
     */
    public CounterSiegeCloseResult failGlitchedCounterSiege(
            String eventWorldId, City city, String battleId,
            String attackingGuildId, long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String id = requireId(battleId, "battleId");
        String guildId = requireId(attackingGuildId, "attackingGuildId");
        requirePositiveRevision(eventWorldRevision);

        CounterSiegeBattleRecord battle = activeCounterSieges.get(city);
        if (battle == null) {
            CounterSiegeBattleRecord old = counterSiegeBattleEvents.get(id);
            if (old != null && old.getCity() == city
                    && old.getAttackingGlitchedGuildId().equals(guildId)) {
                return CounterSiegeCloseResult.DUPLICATE_EVENT_IGNORED;
            }
            throw new IllegalStateException("no matching active counter-siege");
        }
        requireMatchingBattle(battle, id, guildId);
        requireNewerRevision(eventWorldRevision);
        activeCounterSieges.remove(city);
        revision = eventWorldRevision;
        return CounterSiegeCloseResult.LORD_WITHDREW_TO_ZEROHEART;
    }

    /**
     * On success, the same original Boss NPC returns to its own city and resumes
     * the city-lord Boss role. His historical exile, hidden region, and tech
     * transfer remain recorded. The city technology is no longer active inside
     * ZEROHEART's final encounter once its source city has been reclaimed.
     */
    public ReclaimResult applyGlitchedCounterSiegeReclaim(
            String eventWorldId, City city, String battleId,
            String victoriousGlitchedGuildId, GuildFaction attackingGuildFaction,
            long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        if (attackingGuildFaction != GuildFaction.GLITCHED) {
            throw new IllegalArgumentException("only a Glitched faction guild may reclaim a city");
        }
        String id = requireId(battleId, "battleId");
        String guildId = requireId(victoriousGlitchedGuildId, "victoriousGlitchedGuildId");
        requirePositiveRevision(eventWorldRevision);

        CounterSiegeRecord replay = reclaimEvents.get(id);
        if (replay != null) {
            if (replay.getCity() != city
                    || !replay.getVictoriousGlitchedGuildId().equals(guildId)) {
                throw new IllegalArgumentException("reclaim event id was reused with conflicting data");
            }
            return ReclaimResult.DUPLICATE_EVENT_IGNORED;
        }
        CounterSiegeBattleRecord battle = activeCounterSieges.get(city);
        if (battle == null) throw new IllegalStateException("original Lord must join the battle before reclaim");
        requireMatchingBattle(battle, id, guildId);
        if (reclamations.containsKey(city)) {
            throw new IllegalStateException("city has already been reclaimed");
        }
        requireNewerRevision(eventWorldRevision);

        CounterSiegeRecord record = new CounterSiegeRecord(
                city, id, guildId, city.getLordBossName(), eventWorldRevision);
        activeCounterSieges.remove(city);
        reclamations.put(city, record);
        reclaimEvents.put(id, record);
        revision = eventWorldRevision;
        return ReclaimResult.CITY_RECLAIMED;
    }

    /**
     * A verified hidden-region quest suppresses the corresponding ZEROHEART
     * module in the final encounter, without erasing the original tech transfer.
     */
    public boolean applyHiddenAreaCountermeasure(
            String eventWorldId, City city, String questEventId,
            long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String eventId = requireId(questEventId, "questEventId");
        requirePositiveRevision(eventWorldRevision);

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

    /**
     * Split a reclaimed city's net distributable CRED equally among all eligible
     * Glitched-faction accounts in one immutable server-supplied eligibility
     * snapshot. It is not limited to the victorious guild or siege participants.
     *
     * Supply NET distributable CRED after the city's operating costs and reserve.
     * One Principal/account counts once regardless of character count. Integer
     * remainder carries forward. A payout event is idempotent. This is game
     * currency only and never ICP, cash, or a withdrawable claim.
     */
    public RevenueDistribution distributeReclaimedCityNetRevenue(
            String eventWorldId, City city, String eventId,
            String eligibilitySnapshotId, long netDistributableCityCred,
            int eligibleGlitchedAccounts, long eventWorldRevision) {
        requireWorld(eventWorldId);
        if (city == null) throw new IllegalArgumentException("city is required");
        String payoutId = requireId(eventId, "eventId");
        String snapshotId = requireId(eligibilitySnapshotId, "eligibilitySnapshotId");
        requirePositiveRevision(eventWorldRevision);
        if (netDistributableCityCred < 0L || eligibleGlitchedAccounts < 0) {
            throw new IllegalArgumentException("distribution values must not be negative");
        }

        String fingerprint = city.getId() + "|" + snapshotId + "|"
                + netDistributableCityCred + "|" + eligibleGlitchedAccounts;
        RevenueDistribution replay = revenueDistributions.get(payoutId);
        if (replay != null) {
            if (!fingerprint.equals(revenueEventFingerprints.get(payoutId))) {
                throw new IllegalArgumentException("revenue event id was reused with conflicting data");
            }
            return replay;
        }
        if (!reclamations.containsKey(city)) {
            throw new IllegalStateException("only a reclaimed city can distribute Glitched faction revenue");
        }
        requireNewerRevision(eventWorldRevision);

        long carry = retainedRevenueRemainders.getOrDefault(city, 0L);
        long available = Math.addExact(netDistributableCityCred, carry);
        long perAccount = eligibleGlitchedAccounts == 0
                ? 0L : available / eligibleGlitchedAccounts;
        long distributed = Math.multiplyExact(perAccount, (long) eligibleGlitchedAccounts);
        long remainder = available - distributed;
        RevenueDistribution result = new RevenueDistribution(
                city, payoutId, snapshotId, eligibleGlitchedAccounts,
                netDistributableCityCred, available, perAccount,
                distributed, remainder, eventWorldRevision);
        retainedRevenueRemainders.put(city, remainder);
        revenueDistributions.put(payoutId, result);
        revenueEventFingerprints.put(payoutId, fingerprint);
        revision = eventWorldRevision;
        return result;
    }

    public String getWorldId() { return worldId; }
    public long getRevision() { return revision; }
    public int getHistoricalExiledLordCount() { return exiles.size(); }
    /** Historical count: includes Lords who have since returned home. */
    public int getExiledLordCount() { return exiles.size(); }
    public int getIntegratedTechnologyCount() { return exiles.size(); }
    public int getUnlockedHiddenRegionCount() { return exiles.size(); }
    public int getCompletedCountermeasureCount() { return countermeasures.size(); }
    public int getReclaimedCityCount() { return reclamations.size(); }

    public CityLordStatus getCityLordStatus(City city) {
        if (city == null) throw new IllegalArgumentException("city is required");
        if (reclamations.containsKey(city)) return CityLordStatus.RETURNED_AS_CITY_LORD_BOSS;
        if (activeCounterSieges.containsKey(city)) return CityLordStatus.FIGHTING_ALONGSIDE_GLITCHED;
        if (exiles.containsKey(city)) return CityLordStatus.EXILED_AT_ZEROHEART;
        return CityLordStatus.CITY_LORD_BOSS_AT_HOME;
    }

    public boolean isOriginalLordBossAtHome(City city) {
        CityLordStatus status = getCityLordStatus(city);
        return status == CityLordStatus.CITY_LORD_BOSS_AT_HOME
                || status == CityLordStatus.RETURNED_AS_CITY_LORD_BOSS;
    }

    public boolean isOriginalLordFightingAlongsideGlitched(City city) {
        return city != null && activeCounterSieges.containsKey(city);
    }

    public boolean isLordExiled(City city) {
        return city != null && exiles.containsKey(city)
                && !reclamations.containsKey(city)
                && !activeCounterSieges.containsKey(city);
    }

    /** The Lord remains alive in the central city until counter-siege battle begins. */
    public boolean isExiledLordAlive(City city) {
        return isLordExiled(city) || isOriginalLordFightingAlongsideGlitched(city);
    }

    public boolean isHiddenRegionUnlocked(City city) {
        return city != null && exiles.containsKey(city);
    }

    public boolean isTechnologyIntegrated(City city) {
        return city != null && exiles.containsKey(city);
    }

    public boolean isTechnologyActiveInFinalFight(City city) {
        return isTechnologyIntegrated(city)
                && !countermeasures.contains(city)
                && !reclamations.containsKey(city);
    }

    public boolean hasCompletedCountermeasure(City city) {
        return city != null && countermeasures.contains(city);
    }

    public boolean isCityReclaimedByGlitchedFaction(City city) {
        return city != null && reclamations.containsKey(city);
    }

    public ExileRecord getExileRecord(City city) {
        return city == null ? null : exiles.get(city);
    }

    public CounterSiegeBattleRecord getActiveCounterSiege(City city) {
        return city == null ? null : activeCounterSieges.get(city);
    }

    public CounterSiegeRecord getCounterSiegeRecord(City city) {
        return city == null ? null : reclamations.get(city);
    }

    public Map<City, ExileRecord> getExileRecords() {
        EnumMap<City, ExileRecord> snapshot = new EnumMap<>(City.class);
        snapshot.putAll(exiles);
        return Collections.unmodifiableMap(snapshot);
    }

    public int getActiveFinalFightTechnologyCount() {
        int count = 0;
        for (City city : City.values()) if (isTechnologyActiveInFinalFight(city)) count++;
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

    public long getRetainedRevenueRemainder(City city) {
        return city == null ? 0L : retainedRevenueRemainders.getOrDefault(city, 0L);
    }

    public RevenueDistribution getRevenueDistribution(String eventId) {
        return eventId == null ? null : revenueDistributions.get(eventId);
    }

    private void requireMatchingBattle(CounterSiegeBattleRecord battle,
                                       String battleId, String guildId) {
        if (!battle.getBattleId().equals(battleId)
                || !battle.getAttackingGlitchedGuildId().equals(guildId)) {
            throw new IllegalArgumentException("counter-siege does not match the active battle and guild");
        }
    }

    private void requireWorld(String incomingWorldId) {
        String id = requireId(incomingWorldId, "eventWorldId");
        if (!worldId.equals(id)) throw new IllegalArgumentException("event belongs to a different world");
    }

    private void requireNewerRevision(long incomingRevision) {
        if (incomingRevision <= revision) throw new IllegalArgumentException("stale or duplicate world revision");
    }

    private static void requirePositiveRevision(long value) {
        if (value < 1L) throw new IllegalArgumentException("event revision must be positive");
    }

    private static String requireId(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        return value;
    }
}
