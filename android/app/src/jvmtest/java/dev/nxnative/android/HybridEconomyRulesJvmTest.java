package dev.nxnative.android;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.security.GeneralSecurityException;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** JVM tests for local 24-hour jobs, cross-progression and anti-tamper boundaries. */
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

    private static void expectSecurityFailure(byte[] envelope, SecretKey key, String message)
            throws Exception {
        try {
            LocalSaveCrypto.decrypt(envelope, key);
            throw new AssertionError(message);
        } catch (GeneralSecurityException expected) {
            // Expected.
        }
    }

    private interface CheckedRunnable {
        void run() throws Exception;
    }

    private static final class TestContext extends Context {
        private final File noBackupDirectory;
        TestContext(File noBackupDirectory) { this.noBackupDirectory = noBackupDirectory; }
        @Override public File getNoBackupFilesDir() { return noBackupDirectory; }
    }

    private static void expectIOException(CheckedRunnable action, String message) throws Exception {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IOException expected) {
            // Expected.
        }
    }

    private static void expectDispatchOverflow(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalStateException | ArithmeticException expected) {
            // Both balance-cap and exact-revision overflow are explicit rejections.
        }
    }

    private static LocalProgressionBenefits benefitsForJob(LocalIdleEconomy.JobType job) {
        LocalProgressionBenefits.GlobalProfession profession;
        int bossWins = 0;
        switch (job) {
            case MERCHANT_CARAVAN:
                profession = LocalProgressionBenefits.GlobalProfession.MERCHANT;
                break;
            case NIGHT_RELIC_SURVEY:
                profession = LocalProgressionBenefits.GlobalProfession.GHOST;
                break;
            case SIGNAL_CALIBRATION:
                profession = LocalProgressionBenefits.GlobalProfession.SIGNALIST;
                break;
            case MECH_WORKSHOP:
                profession = LocalProgressionBenefits.GlobalProfession.BREAKER;
                break;
            case GLASSHOUSE_RESEARCH:
                profession = LocalProgressionBenefits.GlobalProfession.INTERFACE;
                break;
            case ANOMALY_STUDY:
                profession = LocalProgressionBenefits.GlobalProfession.GLITCHED;
                break;
            case BOSS_MEMORY_RESEARCH:
                profession = LocalProgressionBenefits.GlobalProfession.NONE;
                bossWins = 1;
                break;
            default:
                profession = LocalProgressionBenefits.GlobalProfession.NONE;
                break;
        }
        return LocalProgressionBenefits.fromCanonicalWorldProfile(80, profession, bossWins, 4);
    }

    private static LocalIdleEconomy.Resource expectedResource(LocalIdleEconomy.JobType job) {
        switch (job) {
            case SALVAGE_RUN: return LocalIdleEconomy.Resource.SCRAP;
            case ROOFTOP_GARDEN: return LocalIdleEconomy.Resource.HERB;
            case NEIGHBORHOOD_COURIER:
            case MERCHANT_CARAVAN: return LocalIdleEconomy.Resource.COURIER_STAMP;
            case NIGHT_RELIC_SURVEY: return LocalIdleEconomy.Resource.RELIC_DUST;
            case SIGNAL_CALIBRATION: return LocalIdleEconomy.Resource.DATA_SHARD;
            case MECH_WORKSHOP: return LocalIdleEconomy.Resource.MECH_PART;
            case GLASSHOUSE_RESEARCH: return LocalIdleEconomy.Resource.BIO_SAMPLE;
            case ANOMALY_STUDY: return LocalIdleEconomy.Resource.ANOMALY_FRAGMENT;
            case BOSS_MEMORY_RESEARCH: return LocalIdleEconomy.Resource.MEMORY_ECHO;
            default: throw new AssertionError("unknown local job " + job);
        }
    }

    private static int expectedBaseResourceAmount(LocalIdleEconomy.JobType job) {
        switch (job) {
            case SALVAGE_RUN: return 4;
            case ROOFTOP_GARDEN: return 4;
            case NEIGHBORHOOD_COURIER: return 2;
            case MERCHANT_CARAVAN: return 5;
            case NIGHT_RELIC_SURVEY: return 2;
            case SIGNAL_CALIBRATION: return 3;
            case MECH_WORKSHOP: return 5;
            case GLASSHOUSE_RESEARCH: return 5;
            case ANOMALY_STUDY: return 1;
            case BOSS_MEMORY_RESEARCH: return 2;
            default: throw new AssertionError("unknown local job " + job);
        }
    }

    private static boolean expectedJobUnlock(
            LocalProgressionBenefits.GlobalProfession profession,
            int level,
            int bossWins,
            LocalIdleEconomy.JobType job) {
        switch (job) {
            case SALVAGE_RUN:
            case ROOFTOP_GARDEN:
            case NEIGHBORHOOD_COURIER:
                return true;
            case MERCHANT_CARAVAN:
                return profession == LocalProgressionBenefits.GlobalProfession.MERCHANT
                        && level >= 10;
            case NIGHT_RELIC_SURVEY:
                return profession == LocalProgressionBenefits.GlobalProfession.GHOST
                        && level >= 10;
            case SIGNAL_CALIBRATION:
                return profession == LocalProgressionBenefits.GlobalProfession.SIGNALIST
                        && level >= 10;
            case MECH_WORKSHOP:
                return profession == LocalProgressionBenefits.GlobalProfession.BREAKER
                        && level >= 20;
            case GLASSHOUSE_RESEARCH:
                return profession == LocalProgressionBenefits.GlobalProfession.INTERFACE
                        && level >= 20;
            case ANOMALY_STUDY:
                return profession == LocalProgressionBenefits.GlobalProfession.GLITCHED
                        && level >= 20;
            case BOSS_MEMORY_RESEARCH:
                return bossWins >= 1;
            default:
                return false;
        }
    }


    private static byte[] dispatchPayload(long revision, long startedAt, long lastObservedAt,
                                          int localCred, LocalIdleEconomy.Resource seededResource,
                                          int seededAmount) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.write(new byte[] {'N', 'E', 'D', 'I', 'S', 'P', '0', '1'});
        out.writeInt(1);
        out.writeLong(revision);
        out.writeBoolean(true);
        out.writeLong(startedAt);
        out.writeInt(LocalIdleEconomy.JobType.SALVAGE_RUN.ordinal());
        out.writeLong(lastObservedAt);
        out.writeInt(localCred);
        out.writeInt(LocalIdleEconomy.Resource.values().length);
        for (LocalIdleEconomy.Resource resource : LocalIdleEconomy.Resource.values()) {
            out.writeInt(resource == seededResource ? seededAmount : 0);
        }
        out.flush();
        return bytes.toByteArray();
    }

    private static void assertRejectedTapIsAtomic(LocalDispatchLedger ledger, long now,
                                                   String message) {
        byte[] before = ledger.encode();
        expectDispatchOverflow(() -> ledger.tap(LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                now, LocalProgressionBenefits.starter()), message);
        check(Arrays.equals(before, ledger.encode()),
                message + "; rejected tap changed the serialized ledger");
    }


    private static void testAndroidLocalSaveVault() throws Exception {
        File root = Files.createTempDirectory("neon-eden-vault-jvm").toFile();
        TestContext context = new TestContext(root);
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        SecretKey key = generator.generateKey();
        AndroidLocalSaveKeyStore.setKeyForTest(key);

        File directory = new File(root, "neon_eden_local");
        File save = new File(directory, "story_world.dat");
        File backup = new File(save.getPath() + ".bak");
        File fresh = new File(save.getPath() + ".new");

        byte[] original = "persisted-story-save".getBytes(StandardCharsets.UTF_8);
        AndroidLocalSaveVault.save(context, "story_world", original, 1L);
        check(Arrays.equals(original, AndroidLocalSaveVault.load(context, "story_world")),
                "AndroidLocalSaveVault saves and restores the real encrypted slot class");

        // Simulate AtomicFile.startWrite() having renamed the old base to .bak
        // before a process/device interruption.
        byte[] recoverable = "recoverable-backup-save".getBytes(StandardCharsets.UTF_8);
        Files.write(backup.toPath(), LocalSaveCrypto.encrypt(recoverable, key, 2L));
        if (save.exists()) Files.delete(save.toPath());
        check(Arrays.equals(recoverable, AndroidLocalSaveVault.load(context, "story_world")),
                "load recovers a valid .bak file when the base path is absent");
        check(save.isFile() && !backup.exists(),
                "AtomicFile.openRead recovery restores the backup to the base path");

        // Current AOSP behavior for a valid base plus an incomplete .new:
        // discard only the incomplete write and keep the last committed save.
        byte[] incompleteWrite = "partial-new-save".getBytes(StandardCharsets.UTF_8);
        Files.write(fresh.toPath(), incompleteWrite);
        check(Arrays.equals(recoverable, AndroidLocalSaveVault.load(context, "story_world")),
                "openRead keeps the committed base and discards an incomplete .new");
        check(save.isFile() && !fresh.exists(),
                "an incomplete .new is removed when a valid base exists");

        // A lone .new file is evidence of an interrupted/corrupt write, not an
        // empty slot; loading must fail closed instead of returning null.
        if (save.exists()) Files.delete(save.toPath());
        Files.write(fresh.toPath(), new byte[] {1, 2, 3});
        expectIOException(() -> AndroidLocalSaveVault.load(context, "story_world"),
                "orphan .new must not be reported as a missing save");
        Files.delete(fresh.toPath());

        Files.write(save.toPath(), new byte[] {1});
        Files.write(fresh.toPath(), new byte[] {2});
        Files.write(backup.toPath(), new byte[] {3});
        check(AndroidLocalSaveVault.deleteSave(context, "story_world"),
                "deleteSave removes base, .new and .bak files through AtomicFile.delete");
        check(!save.exists() && !fresh.exists() && !backup.exists(),
                "no recoverable sidecar may remain after user deletion");
        check(AndroidLocalSaveVault.load(context, "story_world") == null,
                "an actually empty slot returns null");

        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<Throwable> concurrentFailure = new AtomicReference<>();
        Runnable writer = () -> {
            try {
                start.await();
                for (int i = 0; i < 80; i++) {
                    byte[] value = ("concurrent-save-" + i).getBytes(StandardCharsets.UTF_8);
                    AndroidLocalSaveVault.save(context, "shared", value, i);
                }
            } catch (Throwable failure) {
                concurrentFailure.compareAndSet(null, failure);
            }
        };
        Runnable reader = () -> {
            try {
                start.await();
                for (int i = 0; i < 80; i++) {
                    byte[] value = AndroidLocalSaveVault.load(context, "shared");
                    if (value != null) {
                        String restoredValue = new String(value, StandardCharsets.UTF_8);
                        check(restoredValue.startsWith("concurrent-save-"),
                                "concurrent reads must return a complete committed payload");
                    }
                }
            } catch (Throwable failure) {
                concurrentFailure.compareAndSet(null, failure);
            }
        };
        Runnable deleter = () -> {
            try {
                start.await();
                for (int i = 0; i < 80; i++) {
                    AndroidLocalSaveVault.deleteSave(context, "shared");
                }
            } catch (Throwable failure) {
                concurrentFailure.compareAndSet(null, failure);
            }
        };
        Thread writerThread = new Thread(writer, "vault-writer-test");
        Thread readerThread = new Thread(reader, "vault-reader-test");
        Thread deleterThread = new Thread(deleter, "vault-deleter-test");
        writerThread.start();
        readerThread.start();
        deleterThread.start();
        start.countDown();
        writerThread.join();
        readerThread.join();
        deleterThread.join();
        if (concurrentFailure.get() != null) {
            throw new AssertionError("concurrent vault IO must remain serialized",
                    concurrentFailure.get());
        }

        expectIOException(() -> AndroidLocalSaveVault.save(context, "oversize", new byte[
                (int) (64L * 1024L * 1024L - LocalSaveCrypto.ENVELOPE_OVERHEAD_BYTES + 1L)], 3L),
                "save must reject plaintext whose encrypted envelope would exceed 64 MiB");
        check(!new File(directory, "oversize.dat").exists(),
                "oversized save must be rejected before a file is created");
        try {
            AndroidLocalSaveVault.load(context, "../escape");
            throw new AssertionError("invalid save-slot path must be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        AndroidLocalSaveKeyStore.setKeyForTest(null);
        deleteRecursively(root);
    }

    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) deleteRecursively(child);
        }
        if (file.exists()) file.delete();
    }

    public static void main(String[] args) throws Exception {
        long day = LocalIdleEconomy.CYCLE_DURATION_MS;
        LocalIdleEconomy.State fresh = new LocalIdleEconomy.State();

        LocalIdleEconomy.Result firstTap = LocalIdleEconomy.tap(
                fresh, LocalIdleEconomy.JobType.SALVAGE_RUN, 1_000L);
        check(firstTap.isStarted() && !firstTap.isClaimed(),
                "first daily tap starts one work cycle");
        check(firstTap.getLocalCredGranted() == 0,
                "no reward is granted at cycle start");
        check(firstTap.getRemainingMs() == day,
                "cycle countdown starts at 24 hours");

        LocalIdleEconomy.Result tooEarly = LocalIdleEconomy.tap(
                firstTap.getNextState(), LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                1_000L + day - 1L);
        check(!tooEarly.isClaimed() && tooEarly.getLocalCredGranted() == 0,
                "tap before 24 hours grants nothing");
        check(tooEarly.getNextState().getActiveJob()
                        == LocalIdleEconomy.JobType.SALVAGE_RUN,
                "early tap cannot replace selected job");

        LocalIdleEconomy.Result completed = LocalIdleEconomy.tap(
                firstTap.getNextState(), LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                1_000L + day);
        check(completed.isClaimed() && completed.isStarted(),
                "tap at 24 hours claims one and starts the next cycle");
        check(completed.getLocalCredGranted() == 20,
                "starter profile receives 20 local CRED");
        check(completed.getResourceGranted() == LocalIdleEconomy.Resource.SCRAP
                        && completed.getResourceAmount() == 4,
                "previous job reward is granted, not the newly selected job");
        check(completed.getNextState().getActiveJob()
                        == LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                "selected job is used for the next cycle");

        LocalIdleEconomy.Result missedDays = LocalIdleEconomy.tap(
                completed.getNextState(), LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                1_000L + day + 5L * day);
        check(missedDays.getLocalCredGranted() == 20,
                "several missed days never bank multiple rewards");
        check(missedDays.getResourceGranted() == LocalIdleEconomy.Resource.HERB
                        && missedDays.getResourceAmount() == 4,
                "missed days grant only the one stored job cycle");

        LocalIdleEconomy.Result backwards = LocalIdleEconomy.tap(
                completed.getNextState(), LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                500L);
        check(backwards.isClockMovedBackwards()
                        && backwards.getLocalCredGranted() == 0,
                "clock rollback grants nothing");

        LocalProgressionBenefits merchant = LocalProgressionBenefits.fromCanonicalWorldProfile(
                25, LocalProgressionBenefits.GlobalProfession.MERCHANT, 0, 2);
        check(merchant.getLocalCredPerCycle() == 24,
                "global levels increase local-only CRED in controlled steps");
        check(merchant.getLocalBlueprintTier() == 2,
                "global equipment mastery unlocks local blueprint tier");
        check(merchant.isJobUnlocked(LocalIdleEconomy.JobType.MERCHANT_CARAVAN),
                "merchant class unlocks local caravan job");
        check(!merchant.isJobUnlocked(LocalIdleEconomy.JobType.MECH_WORKSHOP),
                "merchant cannot use another profession's job");

        LocalIdleEconomy.State advancedState = new LocalIdleEconomy.State();
        LocalIdleEconomy.Result advancedStart = LocalIdleEconomy.tap(
                advancedState, LocalIdleEconomy.JobType.MERCHANT_CARAVAN,
                10_000L, merchant);
        LocalIdleEconomy.Result advancedClaim = LocalIdleEconomy.tap(
                advancedStart.getNextState(), LocalIdleEconomy.JobType.MERCHANT_CARAVAN,
                10_000L + day, merchant);
        check(advancedClaim.getLocalCredGranted() == 24,
                "global progression enhances local-only daily income");
        check(advancedClaim.getResourceGranted() == LocalIdleEconomy.Resource.COURIER_STAMP
                        && advancedClaim.getResourceAmount() == 7,
                "merchant route yields a larger local-only courier resource batch");

        LocalProgressionBenefits bossVeteran = LocalProgressionBenefits.fromCanonicalWorldProfile(
                80, LocalProgressionBenefits.GlobalProfession.GLITCHED, 1, 4);
        check(bossVeteran.getLocalCredPerCycle() == 28,
                "global level has a hard local CRED cap");
        check(bossVeteran.getLocalResourceAmount(5) == 9,
                "local material bonus has a bounded progression tier");
        for (int level = 1; level <= 100; level++) {
            LocalProgressionBenefits levelProfile = LocalProgressionBenefits.fromCanonicalWorldProfile(
                    level, LocalProgressionBenefits.GlobalProfession.NONE, 0, 0);
            int thresholdCount = (level >= 10 ? 1 : 0)
                    + (level >= 25 ? 1 : 0)
                    + (level >= 50 ? 1 : 0)
                    + (level >= 80 ? 1 : 0);
            check(levelProfile.getLocalCredPerCycle() == 20 + thresholdCount * 2,
                    "all 100 levels must obey the four-step local CRED progression");
            check(levelProfile.getLocalResourceAmount(7) == 7 + thresholdCount,
                    "all 100 levels must obey the four-step local material progression");
        }
        for (LocalProgressionBenefits.GlobalProfession profession
                : LocalProgressionBenefits.GlobalProfession.values()) {
            for (int level = 1; level <= 100; level++) {
                for (int bossWins = 0; bossWins <= 1; bossWins++) {
                    int mastery = level % 11;
                    LocalProgressionBenefits profile = LocalProgressionBenefits.fromCanonicalWorldProfile(
                            level, profession, bossWins, mastery);
                    int expectedCount = 0;
                    for (LocalIdleEconomy.JobType job : LocalIdleEconomy.JobType.values()) {
                        boolean expected = expectedJobUnlock(profession, level, bossWins, job);
                        check(profile.isJobUnlocked(job) == expected,
                                "profession/job unlock matrix mismatch: " + profession
                                        + " level=" + level + " bossWins=" + bossWins + " job=" + job);
                        if (expected) expectedCount++;
                    }
                    check(profile.getUnlockedJobCount() == expectedCount,
                            "unlocked job count must equal the exact job matrix");
                    check(profile.getLocalBlueprintTier() == Math.min(4, mastery),
                            "blueprint tier must be capped at tier four");
                    check(!profile.canMintWorldAsset() && !profile.canCreateWorldCRED()
                                    && !profile.canCreateTradeableWorldItem(),
                            "every profession/level combination remains local-only");
                }
            }
        }
        check(!merchant.isJobUnlocked(null), "null job identifiers are never unlocked");

        // Every activity must grant the material belonging to the completed
        // activity, even when the player selects a different next activity.
        for (LocalIdleEconomy.JobType job : LocalIdleEconomy.JobType.values()) {
            LocalProgressionBenefits jobBenefits = benefitsForJob(job);
            LocalIdleEconomy.State jobStartState = new LocalIdleEconomy.State();
            LocalIdleEconomy.Result jobStarted = LocalIdleEconomy.tap(
                    jobStartState, job, 5_000L, jobBenefits);
            check(jobStarted.isStarted() && !jobStarted.isClaimed(),
                    "every unlocked job can start exactly one local cycle: " + job);
            LocalIdleEconomy.Result jobClaim = LocalIdleEconomy.tap(
                    jobStarted.getNextState(), LocalIdleEconomy.JobType.SALVAGE_RUN,
                    5_000L + day, jobBenefits);
            check(jobClaim.isClaimed() && jobClaim.getLocalCredGranted() == 28,
                    "every completed job grants the capped local CRED value: " + job);
            check(jobClaim.getResourceGranted() == expectedResource(job),
                    "each job grants its own configured resource: " + job);
            check(jobClaim.getResourceAmount() == expectedBaseResourceAmount(job) + 4,
                    "each job applies the exact level-80 material bonus: " + job);
            check(jobClaim.getNextState().getActiveJob() == LocalIdleEconomy.JobType.SALVAGE_RUN,
                    "claim starts the newly selected next activity: " + job);
        }
        try {
            bossVeteran.getLocalResourceAmount(Integer.MAX_VALUE);
            throw new AssertionError("resource reward overflow must be rejected");
        } catch (ArithmeticException expected) {
            // A wrapped negative local material amount would corrupt the economy.
        }
        expectIllegalArgument(() -> bossVeteran.getLocalResourceAmount(-1),
                "negative base material amounts must be rejected");
        check(bossVeteran.hasBossMemoryResearch(),
                "world boss victory unlocks local memory research");
        check(bossVeteran.isJobUnlocked(LocalIdleEconomy.JobType.ANOMALY_STUDY),
                "glitched profession unlocks local anomaly study");
        check(bossVeteran.isJobUnlocked(LocalIdleEconomy.JobType.BOSS_MEMORY_RESEARCH),
                "boss victory unlocks a local-only research activity");
        check(!bossVeteran.canMintWorldAsset()
                        && !bossVeteran.canCreateWorldCRED()
                        && !bossVeteran.canCreateTradeableWorldItem(),
                "global progression never lets local work mint canonical assets");

        expectIllegalArgument(() -> LocalIdleEconomy.tap(
                new LocalIdleEconomy.State(), LocalIdleEconomy.JobType.MECH_WORKSHOP,
                20_000L, merchant),
                "locked profession job cannot be selected");
        expectIllegalArgument(() -> LocalProgressionBenefits.fromCanonicalWorldProfile(
                101, LocalProgressionBenefits.GlobalProfession.NONE, 0, 0),
                "invalid level must be rejected");

        check(!advancedClaim.isExportable()
                        && !advancedClaim.canBeTraded()
                        && !advancedClaim.canBeRedeemedForICP(),
                "local idle CRED is never exportable, tradeable or redeemable");

        check(HybridWorldBoundary.domainOf(HybridWorldBoundary.DataType.LOCAL_CRED)
                        == HybridWorldBoundary.DataDomain.LOCAL_ONLY,
                "local CRED is local-only");
        check(HybridWorldBoundary.domainOf(HybridWorldBoundary.DataType.WORLD_CRED)
                        == HybridWorldBoundary.DataDomain.WORLD_CANONICAL,
                "World CRED is canonical online data");
        check(!HybridWorldBoundary.mayConvertLocalCredToWorldCred(),
                "local CRED cannot become World CRED");
        check(!HybridWorldBoundary.mayTradeLocalCred(),
                "local CRED cannot be traded");
        check(!HybridWorldBoundary.mayRedeemLocalCredForICP(),
                "local CRED cannot become ICP");
        check(!HybridWorldBoundary.mayMintWorldAssetFromLocal(
                        HybridWorldBoundary.DataType.LOCAL_EQUIPMENT),
                "local gear cannot mint world assets");
        check(!HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.LOCAL_CRED),
                "local currency cannot sync to account");
        check(!HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.BOSS_REWARD_ASSET),
                "local save cannot mint Boss rewards");
        check(HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.COSMETIC_PREFERENCE),
                "non-economic cosmetic preference may sync");
        check(!HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.NON_TRADEABLE_TITLE),
                "local saves cannot award account titles");
        check(!HybridWorldBoundary.maySyncFromLocal(
                        HybridWorldBoundary.DataType.LOCAL_STORY_DISCOVERY),
                "local saves cannot award online story discoveries");
        for (HybridWorldBoundary.DataType type : HybridWorldBoundary.DataType.values()) {
            HybridWorldBoundary.DataDomain expectedDomain;
            switch (type) {
                case LOCAL_CRED:
                case LOCAL_COMMON_MATERIAL:
                case LOCAL_EQUIPMENT:
                case LOCAL_STORY_DISCOVERY:
                    expectedDomain = HybridWorldBoundary.DataDomain.LOCAL_ONLY;
                    break;
                case NON_TRADEABLE_TITLE:
                case COSMETIC_PREFERENCE:
                    expectedDomain = HybridWorldBoundary.DataDomain.ACCOUNT_COSMETIC;
                    break;
                case WORLD_CRED:
                case TRADEABLE_EQUIPMENT:
                case BOSS_REWARD_ASSET:
                case WORLD_HOUSING_ENTITLEMENT:
                    expectedDomain = HybridWorldBoundary.DataDomain.WORLD_CANONICAL;
                    break;
                default:
                    throw new AssertionError("unmapped hybrid boundary type " + type);
            }
            check(HybridWorldBoundary.domainOf(type) == expectedDomain,
                    "every data type must remain in its declared storage domain: " + type);
            check(HybridWorldBoundary.maySyncFromLocal(type)
                            == (type == HybridWorldBoundary.DataType.COSMETIC_PREFERENCE),
                    "only the pure cosmetic preference may sync from a local save: " + type);
            check(!HybridWorldBoundary.mayMintWorldAssetFromLocal(type),
                    "no local data type may mint a World asset: " + type);
            check(HybridWorldBoundary.requiresCanonicalWorldService(type)
                            == (expectedDomain == HybridWorldBoundary.DataDomain.WORLD_CANONICAL),
                    "canonical World data must always require the server authority: " + type);
        }
        expectIllegalArgument(() -> HybridWorldBoundary.domainOf(null),
                "null data types must fail closed at the world boundary");

        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        SecretKey key = generator.generateKey();
        byte[] plaintext = "local-only-character-save".getBytes(StandardCharsets.UTF_8);
        byte[] envelope = LocalSaveCrypto.encrypt(plaintext, key, 7L);
        byte[] restored = LocalSaveCrypto.decrypt(envelope, key);
        check(new String(restored, StandardCharsets.UTF_8).equals(
                        new String(plaintext, StandardCharsets.UTF_8)),
                "AES-GCM local save round-trip");
        check(LocalSaveCrypto.readSequence(envelope) == 7L,
                "save sequence is readable from the header but remains untrusted before decrypt");

        byte[] sequenceTampered = envelope.clone();
        sequenceTampered[15] ^= 0x01;
        expectSecurityFailure(sequenceTampered, key,
                "sequence metadata is included in AES-GCM authenticated data");
        byte[] nonceTampered = envelope.clone();
        nonceTampered[16] ^= 0x01;
        expectSecurityFailure(nonceTampered, key,
                "tampering with the GCM nonce must fail authentication");
        byte[] lengthTampered = envelope.clone();
        lengthTampered[31] ^= 0x01;
        expectSecurityFailure(lengthTampered, key,
                "tampering with ciphertext length must be rejected");

        byte[] tampered = envelope.clone();
        tampered[tampered.length - 1] ^= 0x01;
        expectSecurityFailure(tampered, key, "tampered ciphertext must fail authentication");

        byte[] wrongKeyEnvelope = LocalSaveCrypto.encrypt(plaintext, key, 8L);
        KeyGenerator otherGenerator = KeyGenerator.getInstance("AES");
        otherGenerator.init(256);
        expectSecurityFailure(wrongKeyEnvelope, otherGenerator.generateKey(),
                "unknown Keystore key must fail decryption");

        // The actual local dispatch ledger persists its cycle and balances as one
        // authenticated payload; restore preserves the active 24-hour job.
        LocalDispatchLedger dispatch = new LocalDispatchLedger();
        long dispatchStart = 5_000L;
        LocalDispatchLedger.TapOutcome dispatchStarted = dispatch.tap(
                LocalIdleEconomy.JobType.SALVAGE_RUN, dispatchStart,
                LocalProgressionBenefits.starter());
        check(dispatchStarted.isStarted() && !dispatchStarted.isClaimed(),
                "first in-game dispatch tap starts a single 24-hour job");
        LocalDispatchLedger restoredDispatch = LocalDispatchLedger.decode(dispatch.encode());
        check(restoredDispatch.isActive()
                        && restoredDispatch.getActiveJob() == LocalIdleEconomy.JobType.SALVAGE_RUN,
                "encrypted-save payload can restore the current local job");
        check(restoredDispatch.remainingMs(dispatchStart + day - 1L) == 1L,
                "restored dispatch countdown remains accurate");
        LocalDispatchLedger.TapOutcome dispatchClaimed = restoredDispatch.tap(
                LocalIdleEconomy.JobType.ROOFTOP_GARDEN, dispatchStart + day,
                LocalProgressionBenefits.starter());
        check(dispatchClaimed.isClaimed() && dispatchClaimed.getCredGranted() == 20,
                "one completed local work cycle grants exactly one reward");
        check(restoredDispatch.getLocalCred() == 20
                        && restoredDispatch.getMaterial(LocalIdleEconomy.Resource.SCRAP) == 4,
                "local CRED and materials are stored in the local ledger");
        check(restoredDispatch.getActiveJob() == LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                "claim starts the selected next job");
        LocalDispatchLedger clockRollbackDispatch = LocalDispatchLedger.decode(restoredDispatch.encode());
        LocalDispatchLedger.TapOutcome rollbackDispatch = clockRollbackDispatch.tap(
                LocalIdleEconomy.JobType.SALVAGE_RUN, dispatchStart + day - 1L,
                LocalProgressionBenefits.starter());
        check(rollbackDispatch.isBlockedByClockRollback()
                        && clockRollbackDispatch.getLocalCred() == 20,
                "backwards local clock cannot grant another dispatch reward");
        byte[] dispatchTampered = restoredDispatch.encode();
        dispatchTampered[0] ^= 0x01;
        expectIllegalArgument(() -> LocalDispatchLedger.decode(dispatchTampered),
                "tampered dispatch ledger payload must be rejected");

        // Transaction invariant: every rejected dispatch claim leaves the
        // complete serialized account ledger unchanged.
        final int maxLocalBalance = 100_000_000;
        long atomicTestStart = 1_000L;
        long atomicClaimTime = atomicTestStart + day;
        LocalDispatchLedger credAtCap = LocalDispatchLedger.decode(dispatchPayload(
                0L, atomicTestStart, atomicTestStart, maxLocalBalance, null, 0));
        assertRejectedTapIsAtomic(credAtCap, atomicClaimTime,
                "CRED overflow must reject without partially claiming the cycle");

        LocalDispatchLedger materialAtCap = LocalDispatchLedger.decode(dispatchPayload(
                0L, atomicTestStart, atomicTestStart, 0,
                LocalIdleEconomy.Resource.SCRAP, maxLocalBalance));
        assertRejectedTapIsAtomic(materialAtCap, atomicClaimTime,
                "material overflow must reject without partially crediting CRED or replacing the cycle");

        LocalDispatchLedger revisionAtCap = LocalDispatchLedger.decode(dispatchPayload(
                Long.MAX_VALUE, atomicTestStart, atomicTestStart, 0, null, 0));
        assertRejectedTapIsAtomic(revisionAtCap, atomicClaimTime,
                "revision overflow must reject without changing any ledger field");

        byte[] impossibleClockState = dispatchPayload(
                0L, atomicTestStart, atomicTestStart - 1L, 0, null, 0);
        expectIllegalArgument(() -> LocalDispatchLedger.decode(impossibleClockState),
                "restored active cycle cannot start after the last observed clock time");

        check(LocalSaveCrypto.ENVELOPE_OVERHEAD_BYTES == 48,
                "AES-GCM envelope has the documented 48-byte fixed overhead");
        check(LocalSaveCrypto.envelopeLengthForPlaintext(0) == 48L,
                "empty plaintext still carries the envelope header and authentication tag");
        check(LocalSaveCrypto.envelopeLengthForPlaintext(Integer.MAX_VALUE)
                        == (long) Integer.MAX_VALUE + 48L,
                "envelope length calculation must use long arithmetic");
        expectIllegalArgument(() -> LocalSaveCrypto.envelopeLengthForPlaintext(-1),
                "negative plaintext length must be rejected");

        byte[] vaultSourceBytes = Files.readAllBytes(Paths.get(
                "android/app/src/main/java/dev/nxnative/android/AndroidLocalSaveVault.java"));
        String vaultSource = new String(vaultSourceBytes, StandardCharsets.UTF_8);
        check(vaultSource.contains("LocalSaveCrypto.envelopeLengthForPlaintext(plaintext.length)"),
                "Android save path must reject files that would exceed the readable envelope limit");
        check(vaultSource.contains("atomicFile.delete();"),
                "Android save deletion must call AtomicFile.delete to clean interrupted-write sidecars");
        check(!vaultSource.contains("atomicFile.getBaseFile().delete()"),
                "Android save deletion must not delete only the base file and leave recoverable sidecars");
        check(vaultSource.contains("if (!hasAnySaveFile(file)) return null;"),
                "an absent base file must not hide an interrupted-write backup");
        check(vaultSource.contains("new File(file.getPath() + \".bak\").exists()")
                        && vaultSource.contains("new File(file.getPath() + \".new\").exists()"),
                "save recovery detection must include both AtomicFile sidecars");
        check(!vaultSource.contains("if (!file.exists()) return null;"),
                "load must not treat a missing base file as an empty slot before AtomicFile recovery");
        int loadMethodStart = vaultSource.indexOf(
                "public static byte[] load(Context context, String slot)");
        int deleteMethodStart = vaultSource.indexOf("public static boolean deleteSave", loadMethodStart);
        check(loadMethodStart >= 0 && deleteMethodStart > loadMethodStart,
                "the source guard must locate the exact slot-load method");
        String loadMethod = vaultSource.substring(loadMethodStart, deleteMethodStart);
        check(loadMethod.indexOf("hasAnySaveFile(file)") >= 0
                        && loadMethod.indexOf("atomicFile.openRead()") > loadMethod.indexOf("hasAnySaveFile(file)"),
                "AtomicFile recovery must run after checking for base or sidecar files");

        testAndroidLocalSaveVault();
        System.out.println("ok");
    }
}
