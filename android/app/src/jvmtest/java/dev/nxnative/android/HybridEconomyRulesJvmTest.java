package dev.nxnative.android;

/** JVM tests for offline capped idle jobs and strict local/online economy separation. */
public final class HybridEconomyRulesJvmTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        long hour = 60L * 60L * 1000L;
        LocalIdleEconomy.State firstState = new LocalIdleEconomy.State(
                1_000L, 1_000L, 0);

        LocalIdleEconomy.Result courier = LocalIdleEconomy.claim(
                firstState, LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                1_000L + 20L * hour);
        check(courier.getSimulatedHours() == 4L,
                "offline job accrual is capped at four hours per claim");
        check(courier.getLocalCredGranted() == 48,
                "courier claim reaches but does not exceed local daily CRED cap");
        check(courier.getCommonResourceGranted() == 0,
                "courier does not mint extra materials");
        check(!courier.isExportable() && !courier.canBeTraded()
                        && !courier.canBeRedeemedForICP(),
                "idle output is local-only and non-transferable");

        LocalIdleEconomy.Result secondClaim = LocalIdleEconomy.claim(
                courier.getNextState(), LocalIdleEconomy.JobType.SALVAGE_RUN,
                1_000L + 21L * hour);
        check(secondClaim.getLocalCredGranted() == 0,
                "daily local CRED cap prevents repeated claim inflation");

        LocalIdleEconomy.State partialState = new LocalIdleEconomy.State(
                10_000L, 10_000L, 0);
        LocalIdleEconomy.Result garden = LocalIdleEconomy.claim(
                partialState, LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                10_000L + 3L * hour);
        check(garden.getLocalCredGranted() == 18,
                "garden yields six local CRED per elapsed hour");
        check(garden.getCommonResourceGranted() == 3,
                "garden yields common local herbs only");

        LocalIdleEconomy.Result backwardsClock = LocalIdleEconomy.claim(
                partialState, LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                9_000L);
        check(backwardsClock.isClockMovedBackwards(),
                "backwards device clock grants no rewards");
        check(backwardsClock.getLocalCredGranted() == 0,
                "clock rollback grants zero CRED");

        check(LocalIdleEconomy.MAX_ACTIVE_LOCAL_JOBS == 2,
                "the local idle board has only two active job slots");
        check(LocalIdleEconomy.MAX_HOURS_PER_CLAIM == 4L,
                "offline time does not accumulate without limit");

        check(HybridWorldBoundary.domainOf(HybridWorldBoundary.DataType.LOCAL_CRED)
                        == HybridWorldBoundary.DataDomain.LOCAL_ONLY,
                "local CRED is classified local-only");
        check(HybridWorldBoundary.domainOf(HybridWorldBoundary.DataType.WORLD_CRED)
                        == HybridWorldBoundary.DataDomain.WORLD_CANONICAL,
                "World CRED is canonical online data");
        check(HybridWorldBoundary.mayConvertLocalCredToWorldCred() == false,
                "local CRED cannot be bridged into World CRED");
        check(HybridWorldBoundary.mayTradeLocalCred() == false,
                "local CRED cannot be traded");
        check(HybridWorldBoundary.mayRedeemLocalCredForICP() == false,
                "local CRED cannot be redeemed for ICP");
        check(HybridWorldBoundary.mayMintWorldAssetFromLocal(
                        HybridWorldBoundary.DataType.LOCAL_EQUIPMENT) == false,
                "local gear cannot mint a tradeable world asset");
        check(HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.COSMETIC_PREFERENCE),
                "cosmetic preferences can sync as harmless profile data");
        check(!HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.LOCAL_CRED),
                "local CRED cannot sync to account");
        check(!HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.BOSS_REWARD_ASSET),
                "local save cannot mint a Boss asset");
        System.out.println("ok");
    }
}
