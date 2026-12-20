package dev.nxnative.android;

/** JVM tests for six city-lord exile, hidden-region unlocks and ZEROHEART upgrades. */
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
        check(state.getCentralBossTier()
                        == CityLordExileProgression.CentralBossTier.ZEROHEART_BASE,
                "ZEROHEART starts at its base tier");

        CityLordExileProgression.City first = CityLordExileProgression.City.RAINPORT;
        check("深潮巨匣".equals(first.getLordBossName()),
                "the existing Rainport city Boss is also its original lord");
        check("潮汐向量引擎".equals(first.getTechnologyName()),
                "Rainport contributes its unique tide technology");
        check("沉潮鑄造巷".equals(first.getHiddenRegionName()),
                "Rainport unlocks its own hidden central-city region");

        CityLordExileProgression.ExileResult firstResult = state.applyFirstSiegeExile(
                world, first, "siege-rainport-0001", "guild-harbor", 1L);
        check(firstResult == CityLordExileProgression.ExileResult.FIRST_EXILE_RECORDED,
                "the first verified siege victory exiles the original Boss NPC");
        check(state.isLordExiled(first) && state.isExiledLordAlive(first),
                "the defeated Lord flees alive instead of being killed");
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
                "recapture cannot duplicate a boss upgrade or hidden region");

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

        check(state.getExiledLordCount() == 6, "all six original city Lords can flee to the center");
        check(state.getIntegratedTechnologyCount() == 6,
                "ZEROHEART can receive six unique city technology modules");
        check(state.getUnlockedHiddenRegionCount() == 6,
                "all six hidden central-city regions are unlocked");
        check(state.canEnterZeroheartCoreChamber(),
                "the central core chamber opens after all six Lords arrive");
        check(state.getCentralBossTier()
                        == CityLordExileProgression.CentralBossTier.ZEROHEART_SINGULARITY,
                "six active city technologies reach ZEROHEART singularity tier");

        check(state.applyHiddenAreaCountermeasure(
                        world, CityLordExileProgression.City.IRONWAKE,
                        "quest-iron-countermeasure", revision++),
                "clearing the hidden Ironwake region grants a countermeasure");
        check(state.hasCompletedCountermeasure(CityLordExileProgression.City.IRONWAKE),
                "the countermeasure is recorded once");
        check(state.isTechnologyIntegrated(CityLordExileProgression.City.IRONWAKE),
                "counterplay does not erase the historical technology transfer");
        check(!state.isTechnologyActiveInFinalFight(CityLordExileProgression.City.IRONWAKE),
                "countermeasure suppresses the Ironwake module during the final fight");
        check(state.getIntegratedTechnologyCount() == 6
                        && state.getActiveFinalFightTechnologyCount() == 5,
                "integrated history remains six while one final-fight module is suppressed");

        check(!state.applyHiddenAreaCountermeasure(
                        world, CityLordExileProgression.City.IRONWAKE,
                        "quest-iron-countermeasure", revision - 1L),
                "replaying the same countermeasure receipt is idempotent");
        check(!state.applyHiddenAreaCountermeasure(
                        world, CityLordExileProgression.City.IRONWAKE,
                        "quest-iron-second-receipt", revision++),
                "one city technology can only be countered once");

        final long finalRevision = revision;
        expectIllegalArgument(() -> state.applyFirstSiegeExile(
                "another-world", CityLordExileProgression.City.RAINPORT,
                "cross-world-siege", "guild-x", finalRevision + 2L),
                "a siege receipt from another world is rejected");
        expectIllegalArgument(() -> state.applyFirstSiegeExile(
                world, CityLordExileProgression.City.RAINPORT,
                "siege-stale", "guild-x", 1L),
                "stale world revisions cannot change exile state");
        expectIllegalArgument(() -> state.applyFirstSiegeExile(
                world, CityLordExileProgression.City.IRONWAKE,
                "siege-rainport-0001", "guild-harbor", finalRevision + 2L),
                "a match id cannot be reused for another city");
        expectIllegalArgument(() -> state.applyHiddenAreaCountermeasure(
                world, CityLordExileProgression.City.RAINPORT, "quest-iron-countermeasure",
                finalRevision + 2L),
                "a quest receipt cannot be reused for another hidden region");

        check(state.getExileRecords().size() == 6,
                "the canonical projection exposes all six unique exile records");
        System.out.println("ok");
    }
}
