package dev.nxnative.android;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Career / body morphology / Contract Zero domain rules.
 *
 * Pure human characters can enter Contract Zero only at the ZEROHEART core.
 * The first career prosthesis permanently closes that route, even if later
 * replaced. Cross-city careers require a verified smuggling sequence and a
 * special target-city trial.
 *
 * The hidden profession is an original over-augmentation archetype. Excessive
 * neural/cybernetic output raises psychosis load. At critical load, control
 * breaks down briefly, but the forced response never attacks players, party
 * members, neutral civilians or allied NPCs.
 *
 * This is a deterministic domain model, NOT a world authority. Online callers
 * must verify trial receipts, locations, server RNG item-drop selection,
 * ownership, time and world revision in the authoritative service / canister.
 */
public final class CareerMorphologyProgression {
    private CareerMorphologyProgression() { }

    public enum City {
        RAINPORT("rainport", "雨港市"),
        IRONWAKE("ironwake", "鐵潮城"),
        CROWNMIST("crownmist", "冠霧城"),
        GLASSGARDEN("glassgarden", "玻璃庭市"),
        ASHENWAKE("ashenwake", "灰潮城"),
        NULLSIGNAL("nullsignal", "失訊城");

        private final String id;
        private final String displayName;
        City(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }
        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
    }

    public enum BodyState {
        PURE_HUMAN_FLESH,
        PROFESSION_AUGMENTED_HUMAN,
        GLITCHED_OVERMODIFIED_HUMAN
    }

    public enum EncounterSite {
        CITY_MENTOR_CLINIC,
        ZEROHEART_CORE,
        OTHER
    }

    public enum SmugglingStage {
        UNMARKED_BORDER_ROUTE,
        FALSE_IDENTITY,
        LOCAL_SPONSOR,
        TARGET_CITY_TRIAL
    }

    public enum HiddenSkillTree {
        NEURAL_RAMPAGE("神經暴走", "反射超頻、神經突刺、痛覺屏蔽、極限連鎖"),
        IRON_REVENANT("鋼骸獵殺", "義肢重構、液壓突進、動能反震、獵殺型態"),
        ZEROHEART_RESONANCE("零心共鳴", "訊號吞噬、相位錯位、零域干涉、心核共振");

        private final String displayName;
        private final String skills;
        HiddenSkillTree(String displayName, String skills) {
            this.displayName = displayName;
            this.skills = skills;
        }
        public String getDisplayName() { return displayName; }
        public String getSkills() { return skills; }
    }

    public enum PsychosisStage {
        CALM("穩定", 0, 24),
        SENSORY_DRIFT("感官偏移", 25, 44),
        INTRUSIVE_SIGNALS("侵入訊號", 45, 64),
        FRACTURE("人格裂隙", 65, 84),
        CRITICAL("臨界失控", 85, 99),
        BREAKDOWN("神機錯亂", 100, 100);

        private final String displayName;
        private final int min;
        private final int max;
        PsychosisStage(String displayName, int min, int max) {
            this.displayName = displayName;
            this.min = min;
            this.max = max;
        }
        public String getDisplayName() { return displayName; }
        public int getMin() { return min; }
        public int getMax() { return max; }
    }

    public enum OverdriveIntensity {
        CONTROLLED(10),
        AGGRESSIVE(19),
        LIMIT_BREAK(31);

        private final int baseLoad;
        OverdriveIntensity(int baseLoad) { this.baseLoad = baseLoad; }
    }

    public enum LifeSkill {
        // Rainport
        WATERWAY_NAVIGATION(City.RAINPORT, "水路導航"),
        SALVAGE_APPRAISAL(City.RAINPORT, "拾荒鑑識"),
        FLOATING_MARKET_TRADE(City.RAINPORT, "浮港議價"),
        HARBOR_RIGGING(City.RAINPORT, "港區繩索工藝"),
        CONTRABAND_LOGISTICS(City.RAINPORT, "走私貨運辨識"),
        // Ironwake
        MECHANICAL_FORGING(City.IRONWAKE, "機械鍛造"),
        MACHINE_CALIBRATION(City.IRONWAKE, "機械校準"),
        MAGRAIL_MAINTENANCE(City.IRONWAKE, "磁軌維護"),
        HEAVY_DISASSEMBLY(City.IRONWAKE, "重型拆解"),
        DEVICE_FABRICATION(City.IRONWAKE, "裝置製作"),
        // Crownmist
        IDENTITY_FORGERY(City.CROWNMIST, "身份偽造"),
        CORPORATE_NEGOTIATION(City.CROWNMIST, "企業談判"),
        SURVEILLANCE_ANALYSIS(City.CROWNMIST, "監控分析"),
        DATA_FORENSICS(City.CROWNMIST, "資料鑑識"),
        HIGHRISE_ETIQUETTE(City.CROWNMIST, "高塔社交"),
        // Glassgarden
        BOTANY(City.GLASSGARDEN, "園藝培育"),
        SYMBIOTE_CULTIVATION(City.GLASSGARDEN, "共生培養"),
        BIOCHEMISTRY(City.GLASSGARDEN, "藥劑調配"),
        CREATURE_HUSBANDRY(City.GLASSGARDEN, "生物照護"),
        TOXIN_RESEARCH(City.GLASSGARDEN, "毒素研究"),
        // Ashenwake
        FIRST_AID(City.ASHENWAKE, "急救處置"),
        COMMUNITY_COOKING(City.ASHENWAKE, "社區料理"),
        COMMUNITY_REPAIR(City.ASHENWAKE, "社區建設"),
        ESCORT_PLANNING(City.ASHENWAKE, "護送規劃"),
        TRAP_CRAFT(City.ASHENWAKE, "陷阱製作"),
        // Nullsignal
        SIGNAL_TRACING(City.NULLSIGNAL, "訊號追蹤"),
        ARCHIVE_RECOVERY(City.NULLSIGNAL, "檔案復原"),
        CIPHER_BREAKING(City.NULLSIGNAL, "密碼破解"),
        MEMORY_RESTORATION(City.NULLSIGNAL, "記憶修復"),
        UNDERGROUND_COURIER(City.NULLSIGNAL, "地下郵差");

        private final City city;
        private final String displayName;
        LifeSkill(City city, String displayName) {
            this.city = city;
            this.displayName = displayName;
        }
        public City getCity() { return city; }
        public String getDisplayName() { return displayName; }
    }

    /** Three signature career lines for each city. */
    public enum Profession {
        // RAINPORT
        TIDE_BREAKER(City.RAINPORT, "潮汐遊擊師", "潮脈義足",
                "迴潮突刺／浪返連斬／暴雨相位／終式：斷潮穿行",
                LifeSkill.WATERWAY_NAVIGATION, LifeSkill.HARBOR_RIGGING, LifeSkill.CONTRABAND_LOGISTICS),
        DEEP_HOOK_HUNTER(City.RAINPORT, "深鉤獵手", "深鉤義臂",
                "錨鎖牽引／潮汐標記／魚叉回收／終式：深淵拖曳",
                LifeSkill.WATERWAY_NAVIGATION, LifeSkill.SALVAGE_APPRAISAL, LifeSkill.HARBOR_RIGGING),
        SALVAGE_NAVIGATOR(City.RAINPORT, "拾荒導航師", "潮汐測距義眼",
                "殘響掃描／弱點拆解／裂隙標記／終式：港區撤離線",
                LifeSkill.SALVAGE_APPRAISAL, LifeSkill.FLOATING_MARKET_TRADE, LifeSkill.CONTRABAND_LOGISTICS),

        // IRONWAKE
        FORGE_BREAKER(City.IRONWAKE, "熔爐破陣者", "熔核義肩與液壓義臂",
                "熱壓破甲／爐心震拳／過載格擋／終式：熔脈崩城",
                LifeSkill.MECHANICAL_FORGING, LifeSkill.HEAVY_DISASSEMBLY, LifeSkill.MACHINE_CALIBRATION),
        MAGRAIL_GUNNER(City.IRONWAKE, "磁軌槍械師", "磁軌穩定義臂",
                "磁軌點射／反衝鎖定／穿甲折射／終式：軌道貫穿",
                LifeSkill.MAGRAIL_MAINTENANCE, LifeSkill.MACHINE_CALIBRATION, LifeSkill.DEVICE_FABRICATION),
        MECHWRIGHT(City.IRONWAKE, "機械鍛造師", "精密工匠義手",
                "戰術炮台／磁吸拆解／模組過載／終式：工蜂矩陣",
                LifeSkill.MECHANICAL_FORGING, LifeSkill.DEVICE_FABRICATION, LifeSkill.HEAVY_DISASSEMBLY),

        // CROWNMIST
        SHADE_INFILTRATOR(City.CROWNMIST, "幽影滲透師", "光學折射義脊",
                "視覺折光／無聲穿越／偽裝殘像／終式：影域潛行",
                LifeSkill.IDENTITY_FORGERY, LifeSkill.SURVEILLANCE_ANALYSIS, LifeSkill.HIGHRISE_ETIQUETTE),
        BALANCE_MARKSMAN(City.CROWNMIST, "天衡狙擊師", "稜鏡穩像義眼",
                "弱點定標／折射彈道／高塔制敵／終式：天秤裁線",
                LifeSkill.SURVEILLANCE_ANALYSIS, LifeSkill.DATA_FORENSICS, LifeSkill.CORPORATE_NEGOTIATION),
        MIRROR_HACKER(City.CROWNMIST, "鏡像駭客", "鏡像神經接口",
                "無人機接管／鏡像誘餌／門禁反寫／終式：全域盲區",
                LifeSkill.DATA_FORENSICS, LifeSkill.IDENTITY_FORGERY, LifeSkill.CORPORATE_NEGOTIATION),

        // GLASSGARDEN
        SYMBIOTE_WARDEN(City.GLASSGARDEN, "共生守衛", "共生循環義肺",
                "生體護盾／脈衝修復／孢子屏障／終式：共生繭域",
                LifeSkill.SYMBIOTE_CULTIVATION, LifeSkill.CREATURE_HUSBANDRY, LifeSkill.BOTANY),
        SPORE_ALCHEMIST(City.GLASSGARDEN, "孢子煉術師", "生化調配義指",
                "腐蝕孢霧／麻痺花粉／培養液爆裂／終式：夜生花潮",
                LifeSkill.BIOCHEMISTRY, LifeSkill.TOXIN_RESEARCH, LifeSkill.SYMBIOTE_CULTIVATION),
        IRIS_TRACKER(City.GLASSGARDEN, "虹膜獵察師", "虹膜光譜義眼",
                "生命掃描／弱點透析／生態追蹤／終式：萬物顯影",
                LifeSkill.CREATURE_HUSBANDRY, LifeSkill.TOXIN_RESEARCH, LifeSkill.BOTANY),

        // ASHENWAKE
        BLOCK_WARDEN(City.ASHENWAKE, "街區守望者", "壁壘承力義臂",
                "護盾投射／掩體展開／反擊壁壘／終式：街區不倒",
                LifeSkill.COMMUNITY_REPAIR, LifeSkill.ESCORT_PLANNING, LifeSkill.TRAP_CRAFT),
        TRAUMA_MEDTECH(City.ASHENWAKE, "急救義體師", "微創醫療義手",
                "緊急止血／神經穩定／群體急救／終式：灰潮復甦",
                LifeSkill.FIRST_AID, LifeSkill.BIOCHEMISTRY, LifeSkill.COMMUNITY_COOKING),
        ASH_SURVIVOR(City.ASHENWAKE, "灰燼求生者", "環境適應義脊",
                "粉塵潛行／陷阱反制／殘料求生／終式：灰燼撤離",
                LifeSkill.TRAP_CRAFT, LifeSkill.COMMUNITY_REPAIR, LifeSkill.FIRST_AID),

        // NULLSIGNAL
        ECHO_PHANTOM(City.NULLSIGNAL, "回聲幻步師", "相位回聲義踝",
                "殘影位移／回聲誘餌／短距穿牆／終式：無聲折返",
                LifeSkill.SIGNAL_TRACING, LifeSkill.UNDERGROUND_COURIER, LifeSkill.CIPHER_BREAKING),
        SIGNAL_WITCH(City.NULLSIGNAL, "訊號巫術師", "雜訊神經調變器",
                "訊號沉默／電磁反噬／鎖定干擾／終式：黑頻降臨",
                LifeSkill.CIPHER_BREAKING, LifeSkill.SIGNAL_TRACING, LifeSkill.ARCHIVE_RECOVERY),
        MEMORY_REAPER(City.NULLSIGNAL, "記憶收割者", "記憶回溯義眼",
                "記憶標記／殘響抽取／認知斷鏈／終式：回聲清算",
                LifeSkill.MEMORY_RESTORATION, LifeSkill.ARCHIVE_RECOVERY, LifeSkill.UNDERGROUND_COURIER);

        private final City city;
        private final String displayName;
        private final String prosthesis;
        private final String skills;
        private final LifeSkill[] lifeSkills;

        Profession(City city, String displayName, String prosthesis, String skills,
                   LifeSkill life1, LifeSkill life2, LifeSkill life3) {
            this.city = city;
            this.displayName = displayName;
            this.prosthesis = prosthesis;
            this.skills = skills;
            this.lifeSkills = new LifeSkill[]{life1, life2, life3};
        }
        public City getCity() { return city; }
        public String getDisplayName() { return displayName; }
        public String getProsthesis() { return prosthesis; }
        public String getSkills() { return skills; }
        public LifeSkill[] getLifeSkills() { return lifeSkills.clone(); }
    }

    public enum DeathClass {
        ORDINARY_PROFESSION,
        GLITCHED
    }

    public static final class SmugglingRoute {
        private final String routeId;
        private final City targetCity;
        private final Set<SmugglingStage> completedStages = EnumSet.noneOf(SmugglingStage.class);
        private int nextStageIndex;
        private boolean completed;

        private SmugglingRoute(String routeId, City targetCity) {
            this.routeId = routeId;
            this.targetCity = targetCity;
        }
        public String getRouteId() { return routeId; }
        public City getTargetCity() { return targetCity; }
        public Set<SmugglingStage> getCompletedStages() {
            return Collections.unmodifiableSet(EnumSet.copyOf(completedStages));
        }
        public boolean isCompleted() { return completed; }
        public SmugglingStage getNextStage() {
            SmugglingStage[] values = SmugglingStage.values();
            return completed ? null : values[nextStageIndex];
        }
    }

    public static final class OverdriveResult {
        private final int loadAfter;
        private final PsychosisStage stageAfter;
        private final boolean breakdownTriggered;
        private final int forcedBreakdownSeconds;
        private final int scarCount;

        private OverdriveResult(int loadAfter, PsychosisStage stageAfter,
                                boolean breakdownTriggered, int forcedBreakdownSeconds,
                                int scarCount) {
            this.loadAfter = loadAfter;
            this.stageAfter = stageAfter;
            this.breakdownTriggered = breakdownTriggered;
            this.forcedBreakdownSeconds = forcedBreakdownSeconds;
            this.scarCount = scarCount;
        }
        public int getLoadAfter() { return loadAfter; }
        public PsychosisStage getStageAfter() { return stageAfter; }
        public boolean isBreakdownTriggered() { return breakdownTriggered; }
        public int getForcedBreakdownSeconds() { return forcedBreakdownSeconds; }
        public int getScarCount() { return scarCount; }
    }

    public static final class DeathPenaltyRecord {
        private final String deathEventId;
        private final DeathClass deathClass;
        private final String droppedEquippedSlotId;
        private final int droppedItemLifetimeSeconds;
        private final int combatLevelAfter;
        private final int hiddenRankAfter;
        private final int allocatedNodesAfter;
        private final int resonanceAfter;
        private final int overdriveAfter;
        private final int neuralScarsAfter;
        private final int respawnFatigueSeconds;
        private final long credLost;

        private DeathPenaltyRecord(String deathEventId, DeathClass deathClass,
                                   String droppedEquippedSlotId, int droppedItemLifetimeSeconds,
                                   int combatLevelAfter, int hiddenRankAfter,
                                   int allocatedNodesAfter, int resonanceAfter,
                                   int overdriveAfter, int neuralScarsAfter,
                                   int respawnFatigueSeconds, long credLost) {
            this.deathEventId = deathEventId;
            this.deathClass = deathClass;
            this.droppedEquippedSlotId = droppedEquippedSlotId;
            this.droppedItemLifetimeSeconds = droppedItemLifetimeSeconds;
            this.combatLevelAfter = combatLevelAfter;
            this.hiddenRankAfter = hiddenRankAfter;
            this.allocatedNodesAfter = allocatedNodesAfter;
            this.resonanceAfter = resonanceAfter;
            this.overdriveAfter = overdriveAfter;
            this.neuralScarsAfter = neuralScarsAfter;
            this.respawnFatigueSeconds = respawnFatigueSeconds;
            this.credLost = credLost;
        }
        public String getDeathEventId() { return deathEventId; }
        public DeathClass getDeathClass() { return deathClass; }
        public String getDroppedEquippedSlotId() { return droppedEquippedSlotId; }
        public int getDroppedItemLifetimeSeconds() { return droppedItemLifetimeSeconds; }
        public int getCombatLevelAfter() { return combatLevelAfter; }
        public int getHiddenRankAfter() { return hiddenRankAfter; }
        public int getAllocatedNodesAfter() { return allocatedNodesAfter; }
        public int getResonanceAfter() { return resonanceAfter; }
        public int getOverdriveAfter() { return overdriveAfter; }
        public int getNeuralScarsAfter() { return neuralScarsAfter; }
        public int getRespawnFatigueSeconds() { return respawnFatigueSeconds; }
        public long getCredLost() { return credLost; }
    }

    public static final class PlayerCharacter {
        private final String characterId;
        private final City birthCity;
        private City currentCity;
        private BodyState bodyState = BodyState.PURE_HUMAN_FLESH;
        private Profession activeProfession;
        private final Set<Profession> masteredProfessions = EnumSet.noneOf(Profession.class);
        private final Set<LifeSkill> lifeSkills = EnumSet.noneOf(LifeSkill.class);
        private final Map<String, SmugglingRoute> smugglingRoutes = new HashMap<>();
        private boolean everInstalledProfessionProsthesis;
        private boolean contractZeroAccepted;
        private final Set<HiddenSkillTree> hiddenTrees = EnumSet.noneOf(HiddenSkillTree.class);
        private int hiddenCombatLevel = 1;
        private int hiddenRank = 1;
        private int allocatedHiddenNodes;
        private int resonance;
        private int overdriveCharge;
        private int installedForbiddenModules;
        private int permanentInstabilityFloor;
        private int psychosisLoad;
        private int neuralScars;
        private int breakdownSeconds;
        private long lastWorldRevision;
        private final Map<String, DeathPenaltyRecord> deathEvents = new HashMap<>();

        private PlayerCharacter(String characterId, City birthCity) {
            this.characterId = characterId;
            this.birthCity = birthCity;
            this.currentCity = birthCity;
        }

        public String getCharacterId() { return characterId; }
        public City getBirthCity() { return birthCity; }
        public City getCurrentCity() { return currentCity; }
        public BodyState getBodyState() { return bodyState; }
        public Profession getActiveProfession() { return activeProfession; }
        public Set<Profession> getMasteredProfessions() {
            return Collections.unmodifiableSet(EnumSet.copyOf(masteredProfessions));
        }
        public Set<LifeSkill> getLifeSkills() {
            return Collections.unmodifiableSet(EnumSet.copyOf(lifeSkills));
        }
        public boolean hasEverInstalledProfessionProsthesis() { return everInstalledProfessionProsthesis; }
        public boolean isContractZeroAccepted() { return contractZeroAccepted; }
        public Set<HiddenSkillTree> getHiddenTrees() {
            return Collections.unmodifiableSet(EnumSet.copyOf(hiddenTrees));
        }
        public int getHiddenCombatLevel() { return hiddenCombatLevel; }
        public int getHiddenRank() { return hiddenRank; }
        public int getAllocatedHiddenNodes() { return allocatedHiddenNodes; }
        public int getResonance() { return resonance; }
        public int getOverdriveCharge() { return overdriveCharge; }
        public int getInstalledForbiddenModules() { return installedForbiddenModules; }
        public int getPermanentInstabilityFloor() { return permanentInstabilityFloor; }
        public int getPsychosisLoad() { return psychosisLoad; }
        public int getNeuralScars() { return neuralScars; }
        public int getBreakdownSeconds() { return breakdownSeconds; }
        public long getLastWorldRevision() { return lastWorldRevision; }
        public boolean isHiddenProfessionEligible() {
            return bodyState == BodyState.PURE_HUMAN_FLESH
                    && activeProfession == null
                    && !everInstalledProfessionProsthesis
                    && !contractZeroAccepted;
        }
        public PsychosisStage getPsychosisStage() {
            return stageFor(psychosisLoad);
        }
        public boolean isInBreakdown() { return breakdownSeconds > 0; }
        public int getOverdriveCombatBonusPercent() {
            if (!contractZeroAccepted) return 0;
            return Math.min(90, 18 + installedForbiddenModules * 5
                    + (psychosisLoad >= 65 ? 12 : 0));
        }
    }

    public static PlayerCharacter createCharacter(String characterId, City birthCity) {
        String id = requireId(characterId, "characterId");
        if (birthCity == null) throw new IllegalArgumentException("birthCity is required");
        return new PlayerCharacter(id, birthCity);
    }

    /**
     * Records ordinary verified travel between city districts. This changes only
     * the character's current location; it never grants a profession, smuggling
     * credit, prosthesis, or eligibility for a cross-city career trial.
     */
    public static void travelToCity(
            PlayerCharacter character, City destination,
            String verifiedTravelReceiptId, long worldRevision) {
        requireCharacter(character);
        if (destination == null) throw new IllegalArgumentException("destination is required");
        if (destination == character.currentCity) {
            throw new IllegalArgumentException("destination is already the current city");
        }
        requireId(verifiedTravelReceiptId, "verifiedTravelReceiptId");
        requireNewerRevision(character, worldRevision);
        character.currentCity = destination;
        character.lastWorldRevision = worldRevision;
    }

    /** Begins a cross-city smuggling route; this never grants a profession by itself. */
    public static SmugglingRoute beginSmugglingRoute(
            PlayerCharacter character, String routeId, City targetCity, long worldRevision) {
        requireCharacter(character);
        String id = requireId(routeId, "routeId");
        if (targetCity == null || targetCity == character.currentCity) {
            throw new IllegalArgumentException("target must be another city");
        }
        if (character.contractZeroAccepted) {
            throw new IllegalStateException("Glitched characters cannot change to ordinary city professions");
        }
        requireNewerRevision(character, worldRevision);
        if (character.smugglingRoutes.containsKey(id)) {
            throw new IllegalArgumentException("route id already exists");
        }
        SmugglingRoute route = new SmugglingRoute(id, targetCity);
        character.smugglingRoutes.put(id, route);
        character.lastWorldRevision = worldRevision;
        return route;
    }

    /** Each smuggling stage requires its own unique server-verified receipt. */
    public static boolean completeSmugglingStage(
            PlayerCharacter character, String routeId, SmugglingStage stage,
            String verifiedReceiptId, long worldRevision) {
        requireCharacter(character);
        String id = requireId(routeId, "routeId");
        requireId(verifiedReceiptId, "verifiedReceiptId");
        if (stage == null) throw new IllegalArgumentException("stage is required");
        SmugglingRoute route = character.smugglingRoutes.get(id);
        if (route == null || route.completed) {
            throw new IllegalStateException("no active smuggling route");
        }
        requireNewerRevision(character, worldRevision);
        if (route.getNextStage() != stage) {
            throw new IllegalStateException("smuggling stages must be completed in order");
        }
        route.completedStages.add(stage);
        route.nextStageIndex++;
        if (route.nextStageIndex == SmugglingStage.values().length) {
            route.completed = true;
            character.currentCity = route.targetCity;
        }
        character.lastWorldRevision = worldRevision;
        return route.completed;
    }

    /**
     * Complete the target city's special career trial and profession prosthesis
     * surgery. The first prosthesis permanently removes Contract Zero eligibility.
     */
    public static void completeProfessionTrialAndInstallProsthesis(
            PlayerCharacter character, Profession profession, EncounterSite site,
            String verifiedTrialReceiptId, long worldRevision) {
        requireCharacter(character);
        if (profession == null) throw new IllegalArgumentException("profession is required");
        if (site != EncounterSite.CITY_MENTOR_CLINIC) {
            throw new IllegalArgumentException("career surgery must be at a city mentor clinic");
        }
        requireId(verifiedTrialReceiptId, "verifiedTrialReceiptId");
        if (character.contractZeroAccepted) {
            throw new IllegalStateException("Contract Zero permanently locks the Glitched profession");
        }
        if (character.currentCity != profession.getCity()) {
            throw new IllegalStateException("must physically reach the profession's city");
        }
        if (character.currentCity != character.birthCity
                && !hasCompletedRouteTo(character, character.currentCity)) {
            throw new IllegalStateException("cross-city profession requires completed smuggling route");
        }
        if (character.masteredProfessions.contains(profession)) {
            throw new IllegalStateException("profession trial already completed");
        }
        requireNewerRevision(character, worldRevision);

        character.activeProfession = profession;
        character.masteredProfessions.add(profession);
        Collections.addAll(character.lifeSkills, profession.getLifeSkills());
        character.bodyState = BodyState.PROFESSION_AUGMENTED_HUMAN;
        character.everInstalledProfessionProsthesis = true;
        character.lastWorldRevision = worldRevision;
    }

    /** Prosthesis replacement never restores Contract Zero eligibility. */
    public static void replaceCareerProsthesis(
            PlayerCharacter character, Profession profession, String verifiedSurgeryReceipt,
            long worldRevision) {
        requireCharacter(character);
        if (character.contractZeroAccepted || character.bodyState != BodyState.PROFESSION_AUGMENTED_HUMAN) {
            throw new IllegalStateException("only ordinary profession holders can replace a career prosthesis");
        }
        if (profession == null || !character.masteredProfessions.contains(profession)) {
            throw new IllegalArgumentException("profession must already be mastered");
        }
        if (character.currentCity != profession.getCity()) {
            throw new IllegalStateException("must return to that city's clinic to install its prosthesis");
        }
        requireId(verifiedSurgeryReceipt, "verifiedSurgeryReceipt");
        requireNewerRevision(character, worldRevision);
        character.activeProfession = profession;
        Collections.addAll(character.lifeSkills, profession.getLifeSkills());
        character.lastWorldRevision = worldRevision;
    }

    /**
     * Contract Zero can only be accepted at the central ZEROHEART core by a
     * completely unaugmented human-flesh character with no prior profession.
     * Explicit consent is mandatory after the hidden risk briefing.
     */
    public static void acceptContractZero(
            PlayerCharacter character, EncounterSite site, boolean acceptedRiskBriefing,
            String verifiedContractReceipt, long worldRevision) {
        requireCharacter(character);
        if (site != EncounterSite.ZEROHEART_CORE) {
            throw new IllegalArgumentException("Contract Zero is only accepted at the ZEROHEART core");
        }
        if (!acceptedRiskBriefing) {
            throw new IllegalStateException("player must explicitly accept the over-augmentation risk");
        }
        requireId(verifiedContractReceipt, "verifiedContractReceipt");
        if (!character.isHiddenProfessionEligible()) {
            throw new IllegalStateException("Contract Zero requires a pure human-flesh character with no prior career prosthesis");
        }
        requireNewerRevision(character, worldRevision);

        character.contractZeroAccepted = true;
        character.bodyState = BodyState.GLITCHED_OVERMODIFIED_HUMAN;
        character.installedForbiddenModules = 4;
        character.permanentInstabilityFloor = 24;
        character.psychosisLoad = 36;
        character.hiddenTrees.addAll(EnumSet.allOf(HiddenSkillTree.class));
        character.hiddenCombatLevel = 1;
        character.hiddenRank = 1;
        character.lastWorldRevision = worldRevision;
    }

    /** Installs another forbidden module: more output, higher permanent instability. */
    public static void installForbiddenModule(
            PlayerCharacter character, String verifiedModuleReceipt, long worldRevision) {
        requireCharacter(character);
        if (!character.contractZeroAccepted) {
            throw new IllegalStateException("only the Glitched profession can install forbidden modules");
        }
        requireId(verifiedModuleReceipt, "verifiedModuleReceipt");
        requireNewerRevision(character, worldRevision);
        if (character.installedForbiddenModules >= 8) {
            throw new IllegalStateException("forbidden modification capacity is full");
        }
        character.installedForbiddenModules++;
        character.permanentInstabilityFloor = Math.min(70,
                character.permanentInstabilityFloor + 8);
        character.psychosisLoad = Math.min(100, character.psychosisLoad + 9);
        character.lastWorldRevision = worldRevision;
    }

    /**
     * Overdrive is powerful but pushes the hidden character toward breakdown.
     * At 100 load, a short forced hostile-only response occurs and one permanent
     * neural scar is recorded. The character never auto-attacks players,
     * party members, civilians or allied NPCs.
     */
    public static OverdriveResult activateOverdrive(
            PlayerCharacter character, OverdriveIntensity intensity, long worldRevision) {
        requireCharacter(character);
        if (!character.contractZeroAccepted || character.bodyState != BodyState.GLITCHED_OVERMODIFIED_HUMAN) {
            throw new IllegalStateException("only the Glitched profession can activate neural overdrive");
        }
        if (intensity == null) throw new IllegalArgumentException("intensity is required");
        if (character.breakdownSeconds > 0) {
            throw new IllegalStateException("character is still in a neural breakdown");
        }
        requireNewerRevision(character, worldRevision);

        int scarPressure = Math.min(15, character.neuralScars * 3);
        int modulePressure = Math.max(0, character.installedForbiddenModules - 4) * 3;
        int gain = intensity.baseLoad + modulePressure + scarPressure;
        character.psychosisLoad = Math.min(100, character.psychosisLoad + gain);
        boolean broke = character.psychosisLoad >= 100;
        if (broke) {
            character.neuralScars++;
            character.breakdownSeconds = 12;
            character.psychosisLoad = Math.max(PsychosisStage.FRACTURE.getMin(),
                    character.permanentInstabilityFloor + 25);
            character.resonance = 0;
            character.overdriveCharge = 0;
        }
        character.lastWorldRevision = worldRevision;
        return new OverdriveResult(character.psychosisLoad, stageFor(character.psychosisLoad),
                broke, broke ? 12 : 0, character.neuralScars);
    }

    /** Rest, grounding and human contact reduce psychosis without paid items. */
    public static int groundAtSafehouse(
            PlayerCharacter character, String verifiedGroundingReceipt, long worldRevision) {
        requireCharacter(character);
        if (!character.contractZeroAccepted) throw new IllegalStateException("character has no neural overdrive load");
        requireId(verifiedGroundingReceipt, "verifiedGroundingReceipt");
        requireNewerRevision(character, worldRevision);
        character.psychosisLoad = Math.max(character.permanentInstabilityFloor,
                character.psychosisLoad - 22);
        character.breakdownSeconds = Math.max(0, character.breakdownSeconds - 4);
        character.lastWorldRevision = worldRevision;
        return character.psychosisLoad;
    }

    /** Ashenwake/Glassgarden story clinics can treat one scar using earned game resources. */
    public static boolean treatNeuralScar(
            PlayerCharacter character, City clinicCity, String verifiedTreatmentReceipt,
            long worldRevision) {
        requireCharacter(character);
        if (!character.contractZeroAccepted) throw new IllegalStateException("only Glitched characters accrue neural scars");
        if (clinicCity != City.ASHENWAKE && clinicCity != City.GLASSGARDEN) {
            throw new IllegalArgumentException("neural trauma treatment is only available in Ashenwake or Glassgarden");
        }
        if (character.currentCity != clinicCity) {
            throw new IllegalStateException("character must physically visit the treatment clinic");
        }
        requireId(verifiedTreatmentReceipt, "verifiedTreatmentReceipt");
        if (character.neuralScars == 0) return false;
        requireNewerRevision(character, worldRevision);
        character.neuralScars--;
        character.permanentInstabilityFloor = Math.max(24,
                character.permanentInstabilityFloor - 5);
        character.psychosisLoad = Math.max(character.permanentInstabilityFloor,
                character.psychosisLoad - 15);
        character.lastWorldRevision = worldRevision;
        return true;
    }

    public static void allocateHiddenSkillNode(
            PlayerCharacter character, HiddenSkillTree tree, long worldRevision) {
        requireCharacter(character);
        if (!character.contractZeroAccepted) throw new IllegalStateException("hidden skill trees are locked");
        if (tree == null || !character.hiddenTrees.contains(tree)) {
            throw new IllegalArgumentException("unknown hidden skill tree");
        }
        requireNewerRevision(character, worldRevision);
        character.allocatedHiddenNodes++;
        character.lastWorldRevision = worldRevision;
    }

    public static void addHiddenResonance(
            PlayerCharacter character, int amount, long worldRevision) {
        requireCharacter(character);
        if (!character.contractZeroAccepted || amount <= 0) {
            throw new IllegalArgumentException("invalid resonance operation");
        }
        requireNewerRevision(character, worldRevision);
        character.resonance = Math.min(100, character.resonance + amount);
        character.lastWorldRevision = worldRevision;
    }

    /**
     * Apply a verified death. The authoritative service chooses zero or one
     * eligible equipped slot with equal probability for Glitched characters.
     * The client must never choose the slot or supply arbitrary inventory.
     *
     * Ordinary profession: no equipment drop, no CRED/XP loss, 30s fatigue.
     * Glitched: at most one equipped slot drops (180s), rank/level/nodes/
     * resonance/overdrive reset, one neural scar; class/body/story/bank/storage
     * and all other equipment are retained. Event ID makes it idempotent.
     */
    public static DeathPenaltyRecord applyVerifiedDeath(
            PlayerCharacter character, String deathEventId,
            List<String> eligibleEquippedSlots, String serverSelectedDropSlotId,
            long worldRevision) {
        requireCharacter(character);
        String eventId = requireId(deathEventId, "deathEventId");
        if (eligibleEquippedSlots == null) throw new IllegalArgumentException("equipped slot snapshot is required");

        DeathPenaltyRecord replay = character.deathEvents.get(eventId);
        if (replay != null) {
            if (!sameSlot(replay.getDroppedEquippedSlotId(), serverSelectedDropSlotId)) {
                throw new IllegalArgumentException("death event id was reused with different drop result");
            }
            return replay;
        }
        requireNewerRevision(character, worldRevision);

        boolean glitched = character.contractZeroAccepted;
        String droppedSlot = null;
        if (glitched) {
            if (eligibleEquippedSlots.isEmpty()) {
                if (serverSelectedDropSlotId != null) {
                    throw new IllegalArgumentException("cannot drop a slot that is not eligible");
                }
            } else {
                String selected = requireId(serverSelectedDropSlotId, "serverSelectedDropSlotId");
                if (!eligibleEquippedSlots.contains(selected)) {
                    throw new IllegalArgumentException("server-selected slot is not in the eligible equipped snapshot");
                }
                droppedSlot = selected;
            }
        } else if (serverSelectedDropSlotId != null) {
            throw new IllegalArgumentException("ordinary professions never drop equipped items");
        }

        if (glitched) {
            character.hiddenCombatLevel = 1;
            character.hiddenRank = 1;
            character.allocatedHiddenNodes = 0;
            character.resonance = 0;
            character.overdriveCharge = 0;
            character.neuralScars++;
            character.psychosisLoad = Math.max(40,
                    character.permanentInstabilityFloor + character.neuralScars * 4);
            character.breakdownSeconds = 0;
        }

        DeathPenaltyRecord result = new DeathPenaltyRecord(
                eventId,
                glitched ? DeathClass.GLITCHED : DeathClass.ORDINARY_PROFESSION,
                droppedSlot,
                droppedSlot == null ? 0 : 180,
                glitched ? character.hiddenCombatLevel : 0,
                glitched ? character.hiddenRank : 0,
                glitched ? character.allocatedHiddenNodes : 0,
                glitched ? character.resonance : 0,
                glitched ? character.overdriveCharge : 0,
                character.neuralScars,
                glitched ? 45 : 30,
                0L);
        character.deathEvents.put(eventId, result);
        character.lastWorldRevision = worldRevision;
        return result;
    }

    public static boolean tickBreakdown(
            PlayerCharacter character, int elapsedSeconds, long worldRevision) {
        requireCharacter(character);
        if (elapsedSeconds <= 0) throw new IllegalArgumentException("elapsedSeconds must be positive");
        requireNewerRevision(character, worldRevision);
        character.breakdownSeconds = Math.max(0, character.breakdownSeconds - elapsedSeconds);
        character.lastWorldRevision = worldRevision;
        return character.breakdownSeconds > 0;
    }

    private static boolean hasCompletedRouteTo(PlayerCharacter character, City city) {
        for (SmugglingRoute route : character.smugglingRoutes.values()) {
            if (route.completed && route.targetCity == city) return true;
        }
        return false;
    }

    private static PsychosisStage stageFor(int load) {
        if (load <= 24) return PsychosisStage.CALM;
        if (load <= 44) return PsychosisStage.SENSORY_DRIFT;
        if (load <= 64) return PsychosisStage.INTRUSIVE_SIGNALS;
        if (load <= 84) return PsychosisStage.FRACTURE;
        if (load <= 99) return PsychosisStage.CRITICAL;
        return PsychosisStage.BREAKDOWN;
    }

    private static boolean sameSlot(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private static void requireCharacter(PlayerCharacter character) {
        if (character == null) throw new IllegalArgumentException("character is required");
    }

    private static void requireNewerRevision(PlayerCharacter character, long revision) {
        if (revision <= character.lastWorldRevision) {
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
