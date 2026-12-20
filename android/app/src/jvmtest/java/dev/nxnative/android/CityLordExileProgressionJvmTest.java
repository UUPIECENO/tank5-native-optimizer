package dev.nxnative.android;

/** JVM tests for six city-lord exile, allied return-battle, faction dividends and ZEROHEART upgrades. */
public final class CityLordExileProgressionJvmTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void expectIllegalState(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalStateException expected) {
            // Expected.
        }
    }

    public static void main(String[] args) {
        String world = "eclipse-junction-world-01";
        CityLordExileProgression state = new CityLordExileProgression(world);
        check(state.getExiledLordCount() == 0, "a new world has no exiled city lords");
        check(state.getIntegratedTechnologyCount() == 0, "ZEROHEART starts without city modules");
        check(!state.canEnterZeroheartCoreChamber(), "the final core is sealed initially");
        check(!state.isGlitchedGuildModeUnlocked(),
                "Glitched guild counter-siege mode stays locked until all six city lords flee");
        check(state.getCentralBossTier()
                        == CityLordExileProgression.CentralBossTier.ZEROHEART_BASE,
                "ZEROHEART starts at its base tier");

        CityLordExileProgression.City first = CityLordExileProgression.City.RAINPORT;
        check("深潮巨匣".equals(first.getLordBossName()),
                "the existing Rainport city Boss is also its original Lord");
        check("潮汐向量引擎".equals(first.getTechnologyName()),
                "Rainport contributes its unique tide technology");
        check("沉潮鑄造巷".equals(first.getHiddenRegionName()),
                "Rainport unlocks its own hidden central-city region");

        check(state.getCityLordStatus(first)
                        == CityLordExileProgression.CityLordStatus.CITY_LORD_BOSS_AT_HOME,
                "the original Boss starts as the city's Lord NPC");

        CityLordExileProgression.ExileResult firstResult = state.applyFirstSiegeExile(
                world, first, "siege-rainport-0001", "guild-harbor", 1L);
        check(firstResult == CityLordExileProgression.ExileResult.FIRST_EXILE_RECORDED,
                "the first verified siege victory exiles the original Boss NPC");
        check(state.isLordExiled(first) && state.isExiledLordAlive(first),
                "the defeated Lord flees alive to ZEROHEART");
        check(state.getCityLordStatus(first)
                        == CityLordExileProgression.CityLordStatus.EXILED_AT_ZEROHEART,
                "exiled Lord is registered in the central city");
        check(state.isHiddenRegionUnlocked(first),
                "the first city-lord exile unlocks its hidden central-city region");
        check(state.isTechnologyIntegrated(first)
                        && state.isTechnologyActiveInFinalFight(first),
                "the city's technology enhances ZEROHEART");
        check(state.getActiveFinalFightTechnologyCount() == 1,
                "one exile adds exactly one final-boss technology module");
        check(state.getCentralBossTier()
                        == CityLordExileProgression.CentralBossTier.ZEROHEART_ADAPTED,
                "one module advances ZEROHEART to adapted tier");
        check(!state.isGlitchedGuildModeUnlocked(),
                "one exile alone does not open the six-city Glitched guild operation");

        check(state.applyFirstSiegeExile(
                        world, first, "siege-rainport-0001", "guild-harbor", 1L)
                        == CityLordExileProgression.ExileResult.DUPLICATE_EVENT_IGNORED,
                "replaying the same siege event is idempotent");
        check(state.getIntegratedTechnologyCount() == 1,
                "replayed siege cannot duplicate technology");

        check(state.applyFirstSiegeExile(
                        world, first, "siege-rainport-0002", "guild-second", 2L)
                        == CityLordExileProgression.ExileResult.CITY_LORD_ALREADY_EXILED,
                "recapturing a city never exiles the same Lord twice");
        check(state.getIntegratedTechnologyCount() == 1
                        && state.getUnlockedHiddenRegionCount() == 1,
                "duplicate city conquest cannot duplicate technology or hidden region");

        expectIllegalState(() -> state.applyHiddenAreaCountermeasure(
                world, CityLordExileProgression.City.IRONWAKE, "quest-iron-before-exile", 2L),
                "a hidden region quest cannot run before its city-lord exile");

        CityLordExileProgression.City[] cities = CityLordExileProgression.City.values();
        long revision = 2L;
        for (int i = 1; i < cities.length; i++) {
            CityLordExileProgression.City city = cities[i];
            CityLordExileProgression.ExileResult result = state.applyFirstSiegeExile(
                    world, city, "siege-" + city.getId(), "guild-" + city.getId(), revision++);
            check(result == CityLordExileProgression.ExileResult.FIRST_EXILE_RECORDED,
                    "each remaining city contributes one first-exile event");
            check(state.isHiddenRegionUnlocked(city) && state.isTechnologyIntegrated(city),
                    "each exiled city opens a region and transfers its technology");
        }

        check(state.getExiledLordCount() == 6, "all six original city Lords have fled to the center");
        check(state.getIntegratedTechnologyCount() == 6,
                "ZEROHEART receives six unique city technology modules");
        check(state.getUnlockedHiddenRegionCount() == 6,
                "all six hidden central-city regions are unlocked");
        check(state.canEnterZeroheartCoreChamber(),
                "the central core chamber opens after all six Lords arrive");
        check(state.isGlitchedGuildModeUnlocked(),
                "six city-lord exiles permanently unlock Glitched guild counter-siege mode");
        check(state.getCentralBossTier()
                        == CityLordExileProgression.CentralBossTier.ZEROHEART_SINGULARITY,
                "six active city technologies reach ZEROHEART singularity tier");

        // Counter-siege must bring the original Lord into battle as an allied Boss NPC.
        CityLordExileProgression.City reclaimCity = CityLordExileProgression.City.IRONWAKE;
        final long invalidFactionRevision = revision;
        expectIllegalArgument(() -> state.beginGlitchedCounterSiege(
                world, reclaimCity, "bad-faction", "guild-six-city",
                CityLordExileProgression.GuildFaction.SIX_CITY, invalidFactionRevision + 1L),
                "a six-city faction guild cannot start the Glitched counter-siege");
        CityLordExileProgression.CounterSiegeBattleRecord failedBattle =
                state.beginGlitchedCounterSiege(
                        world, reclaimCity, "counter-iron-fail", "guild-glitched-01",
                        CityLordExileProgression.GuildFaction.GLITCHED, revision++);
        check(failedBattle.isOriginalLordOnGlitchedSide(),
                "original Lord joins the Glitched faction's attacking side");
        check(!failedBattle.isOriginalLordPlayerControlled(),
                "original Lord remains an NPC boss rather than a player character");
        check("熔爐君王".equals(failedBattle.getOriginalLordBossName()),
                "Ironwake's own Boss NPC appears on the counter-siege battlefield");
        check(state.isOriginalLordFightingAlongsideGlitched(reclaimCity),
                "city lord combat status is set while battle is active");
        check(state.getCityLordStatus(reclaimCity)
                        == CityLordExileProgression.CityLordStatus.FIGHTING_ALONGSIDE_GLITCHED,
                "the original Lord's battle state is visible");
        check(state.getActiveFinalFightTechnologyCount() == 6,
                "the exiled Lord's technology remains integrated during the counter-siege");

        check(state.failGlitchedCounterSiege(
                        world, reclaimCity, "counter-iron-fail", "guild-glitched-01", revision++)
                        == CityLordExileProgression.CounterSiegeCloseResult.LORD_WITHDREW_TO_ZEROHEART,
                "failed counter-siege returns the allied Lord to ZEROHEART");
        check(state.getCityLordStatus(reclaimCity)
                        == CityLordExileProgression.CityLordStatus.EXILED_AT_ZEROHEART,
                "failed attack leaves the Lord exiled at ZEROHEART");
        check(!state.isCityReclaimedByGlitchedFaction(reclaimCity),
                "failed counter-siege does not reclaim the city");

        CityLordExileProgression.CounterSiegeBattleRecord winningBattle =
                state.beginGlitchedCounterSiege(
                        world, reclaimCity, "counter-iron-win", "guild-glitched-coalition",
                        CityLordExileProgression.GuildFaction.GLITCHED, revision++);
        check("熔爐君王".equals(winningBattle.getOriginalLordBossName()),
                "the original Boss NPC returns to the second counter-siege battle");
        check(state.applyGlitchedCounterSiegeReclaim(
                        world, reclaimCity, "counter-iron-win", "guild-glitched-coalition",
                        CityLordExileProgression.GuildFaction.GLITCHED, revision++)
                        == CityLordExileProgression.ReclaimResult.CITY_RECLAIMED,
                "successful Glitched counter-siege reclaims the city");
        check(state.getCityLordStatus(reclaimCity)
                        == CityLordExileProgression.CityLordStatus.RETURNED_AS_CITY_LORD_BOSS,
                "the original Lord NPC returns home and resumes its city Boss role");
        check(state.isOriginalLordBossAtHome(reclaimCity),
                "returned Lord is the original city's Boss NPC again");
        check(!state.isOriginalLordFightingAlongsideGlitched(reclaimCity),
                "the Lord leaves the attacking party after victory");
        check(state.isCityReclaimedByGlitchedFaction(reclaimCity),
                "reclaim state is persisted");
        check(state.isHiddenRegionUnlocked(reclaimCity),
                "hidden central region remains unlocked after the Lord returns");
        check(state.isTechnologyIntegrated(reclaimCity),
                "historical technology transfer remains recorded");
        check(!state.isTechnologyActiveInFinalFight(reclaimCity),
                "reclaimed city's tech no longer boosts ZEROHEART's next final fight");
        check(state.getIntegratedTechnologyCount() == 6,
                "reclaim does not erase the six historical technology transfers");

        // Whole Glitched faction, not just the successful guild, shares city net CRED equally.
        final long unreclaimedDistributionRevision = revision;
        expectIllegalState(() -> state.distributeReclaimedCityNetRevenue(
                world, CityLordExileProgression.City.RAINPORT, "not-reclaimed",
                "eligible-set-01", 100L, 10, unreclaimedDistributionRevision + 1L),
                "an unreclaimed city cannot distribute a Glitched faction dividend");
        CityLordExileProgression.RevenueDistribution firstDividend =
                state.distributeReclaimedCityNetRevenue(
                        world, reclaimCity, "iron-daily-001", "glitched-members-epoch-01",
                        105L, 10, revision++);
        check(firstDividend.getEligibleGlitchedAccounts() == 10,
                "the full Glitched faction account snapshot is counted");
        check(firstDividend.getPerAccountShareCred() == 10L,
                "all ten faction accounts receive the same CRED share");
        check(firstDividend.getDistributedCred() == 100L
                        && firstDividend.getRetainedRemainderCred() == 5L,
                "remainder is retained instead of giving guild leaders a larger share");
        check(state.getRetainedRevenueRemainder(reclaimCity) == 5L,
                "integer remainder is carried forward for this city");
        check(state.distributeReclaimedCityNetRevenue(
                        world, reclaimCity, "iron-daily-001", "glitched-members-epoch-01",
                        105L, 10, revision - 1L) == firstDividend,
                "replaying the same payout event cannot double distribute");
        final long conflictingDistributionRevision = revision;
        expectIllegalArgument(() -> state.distributeReclaimedCityNetRevenue(
                world, reclaimCity, "iron-daily-001", "changed-eligibility-snapshot",
                105L, 10, conflictingDistributionRevision + 1L),
                "a payout event id cannot be reused with different membership data");

        CityLordExileProgression.RevenueDistribution secondDividend =
                state.distributeReclaimedCityNetRevenue(
                        world, reclaimCity, "iron-daily-002", "glitched-members-epoch-02",
                        25L, 10, revision++);
        check(secondDividend.getAvailableIncludingCarryCred() == 30L
                        && secondDividend.getPerAccountShareCred() == 3L
                        && secondDividend.getRetainedRemainderCred() == 0L,
                "remainder joins the next period and all members still receive the same share");

        // A hidden-region countermeasure suppresses a module but never erases history.
        check(state.applyHiddenAreaCountermeasure(
                        world, reclaimCity, "quest-iron-countermeasure", revision++),
                "clearing the hidden Ironwake region grants a countermeasure");
        check(state.hasCompletedCountermeasure(reclaimCity),
                "the countermeasure is recorded once");
        check(state.isTechnologyIntegrated(reclaimCity),
                "counterplay does not erase the historical technology transfer");
        check(!state.isTechnologyActiveInFinalFight(reclaimCity),
                "the reclaimed or countered city's module is inactive in the final fight");
        check(state.getActiveFinalFightTechnologyCount() == 5,
                "other five city modules remain active");

        final long finalRevision = revision;
        expectIllegalArgument(() -> state.applyFirstSiegeExile(
                "another-world", CityLordExileProgression.City.RAINPORT,
                "cross-world-siege", "guild-x", finalRevision + 2L),
                "a siege receipt from another world is rejected");
        expectIllegalArgument(() -> state.applyFirstSiegeExile(
                world, CityLordExileProgression.City.RAINPORT,
                "siege-stale", "guild-x", 1L),
                "stale world revisions cannot change exile state");
        expectIllegalArgument(() -> state.applyGlitchedCounterSiegeReclaim(
                world, CityLordExileProgression.City.RAINPORT, "no-active-battle",
                "guild-glitched-coalition", CityLordExileProgression.GuildFaction.GLITCHED,
                finalRevision + 2L),
                "a city cannot be reclaimed unless its original Lord joined the active battle");

        check(state.getExileRecords().size() == 6,
                "the canonical projection exposes all six unique exile records");
        check(state.getReclaimedCityCount() == 1,
                "one city is reclaimed and its original Lord has returned");
        System.out.println("ok");
    }
}
