package dev.nxnative.android;

/** JVM tests for capped offline jobs and strict local/online economy separation. */
public final class HybridEconomyRulesJvmTest {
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

    public static void main(String[] args) {
        long hour = 60L * 60L * 1000L;
        LocalIdleEconomy.State firstState = new LocalIdleEconomy.State(
                1_000L, 1_000L, 0);

        LocalIdleEconomy.Result twoJobs = LocalIdleEconomy.claimJobs(
                firstState,
                new LocalIdleEconomy.JobType[]{
                        LocalIdleEconomy.JobType.SALVAGE_RUN,
                        LocalIdleEconomy.JobType.ROOFTOP_GARDEN
                },
                1_000L + 20L * hour);
        check(twoJobs.getSimulatedHours() == 4L,
                "offline job accrual is capped at four hours per claim");
        check(twoJobs.getLocalCredGranted() == 48,
                "two jobs still share one account-wide local CRED cap");
        check(twoJobs.getCommonResourceGranted(LocalIdleEconomy.Resource.SCRAP) == 4,
                "salvage yields common scrap");
        check(twoJobs.getCommonResourceGranted(LocalIdleEconomy.Resource.HERB) == 4,
                "garden yields common herbs");
        check(!twoJobs.isExportable() && !twoJobs.canBeTraded()
                        && !twoJobs.canBeRedeemedForICP(),
                "idle output is local-only and non-transferable");

        LocalIdleEconomy.Result secondClaim = LocalIdleEconomy.claim(
                twoJobs.getNextState(), LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                1_000L + 21L * hour);
        check(secondClaim.getLocalCredGranted() == 0,
                "daily local CRED cap prevents repeated claim inflation");

        LocalIdleEconomy.State halfHourState = new LocalIdleEconomy.State(
                5_000L, 5_000L, 0);
        LocalIdleEconomy.Result halfHourOne = LocalIdleEconomy.claim(
                halfHourState, LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                5_000L + 30L * 60L * 1000L);
        check(halfHourOne.getLocalCredGranted() == 0,
                "a partial hour does not grant early rewards");
        check(halfHourOne.getNextState().getFractionalElapsedMs() == 30L * 60L * 1000L,
                "partial idle time is preserved");
        LocalIdleEconomy.Result halfHourTwo = LocalIdleEconomy.claim(
                halfHourOne.getNextState(), LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                5_000L + 60L * 60L * 1000L);
        check(halfHourTwo.getLocalCredGranted() == 12,
                "two half-hour visits accumulate into one hourly reward");

        LocalIdleEconomy.State partialState = new LocalIdleEconomy.State(
                10_000L, 10_000L, 0);
        LocalIdleEconomy.Result garden = LocalIdleEconomy.claim(
                partialState, LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                10_000L + 3L * hour);
        check(garden.getLocalCredGranted() == 18,
                "garden yields six local CRED per elapsed hour");
        check(garden.getCommonResourceGranted(LocalIdleEconomy.Resource.HERB) == 3,
                "garden yields common local herbs only");

        LocalIdleEconomy.Result backwardsClock = LocalIdleEconomy.claim(
                partialState, LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                9_000L);
        check(backwardsClock.isClockMovedBackwards(),
                "backwards device clock grants no rewards");
        check(backwardsClock.getLocalCredGranted() == 0,
                "clock rollback grants zero CRED");

        check(LocalIdleEconomy.canAssignAnotherJob(0), "first job can be assigned");
        check(LocalIdleEconomy.canAssignAnotherJob(1), "second job can be assigned");
        check(!LocalIdleEconomy.canAssignAnotherJob(2), "third job assignment is blocked");
        expectIllegalArgument(() -> LocalIdleEconomy.claimJobs(
                firstState,
                new LocalIdleEconomy.JobType[]{
                        LocalIdleEconomy.JobType.SALVAGE_RUN,
                        LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                        LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER
                }, 5_000L), "more than two local jobs must be rejected");

        check(HybridWorldBoundary.domainOf(HybridWorldBoundary.DataType.LOCAL_CRED)
                        == HybridWorldBoundary.DataDomain.LOCAL_ONLY,
                "local CRED is classified local-only");
        check(HybridWorldBoundary.domainOf(HybridWorldBoundary.DataType.WORLD_CRED)
                        == HybridWorldBoundary.DataDomain.WORLD_CANONICAL,
                "World CRED is canonical online data");
        check(!HybridWorldBoundary.mayConvertLocalCredToWorldCred(),
                "local CRED cannot be bridged into World CRED");
        check(!HybridWorldBoundary.mayTradeLocalCred(),
                "local CRED cannot be traded");
        check(!HybridWorldBoundary.mayRedeemLocalCredForICP(),
                "local CRED cannot be redeemed for ICP");
        check(!HybridWorldBoundary.mayMintWorldAssetFromLocal(
                        HybridWorldBoundary.DataType.LOCAL_EQUIPMENT),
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
