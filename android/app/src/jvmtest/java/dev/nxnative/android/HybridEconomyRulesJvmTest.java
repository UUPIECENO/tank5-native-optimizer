package dev.nxnative.android;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Tests one-tap 24-hour accrual and authenticated local-save encryption. */
public final class HybridEconomyRulesJvmTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectSecurityFailure(byte[] envelope, SecretKey key, String message)
            throws Exception {
        try {
            LocalSaveCrypto.decrypt(envelope, key);
            throw new AssertionError(message);
        } catch (GeneralSecurityException expected) {
            // Expected: modified or unauthentic save envelope.
        }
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
        check(completed.getLocalCredGranted() == LocalIdleEconomy.LOCAL_CRED_PER_CYCLE,
                "one cycle grants fixed local CRED");
        check(completed.getResourceGranted() == LocalIdleEconomy.Resource.SCRAP
                        && completed.getResourceAmount() == 4,
                "previous job reward is granted, not the newly selected job");
        check(completed.getNextState().getActiveJob()
                        == LocalIdleEconomy.JobType.ROOFTOP_GARDEN,
                "selected job is used for the next cycle");

        LocalIdleEconomy.Result missedDays = LocalIdleEconomy.tap(
                completed.getNextState(), LocalIdleEconomy.JobType.NEIGHBORHOOD_COURIER,
                1_000L + day + 5L * day);
        check(missedDays.getLocalCredGranted() == LocalIdleEconomy.LOCAL_CRED_PER_CYCLE,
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

        check(!completed.isExportable()
                        && !completed.canBeTraded()
                        && !completed.canBeRedeemedForICP(),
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
                "save sequence is authenticated metadata");

        byte[] tampered = envelope.clone();
        tampered[tampered.length - 1] ^= 0x01;
        expectSecurityFailure(tampered, key, "tampered ciphertext must fail authentication");

        byte[] wrongKeyEnvelope = LocalSaveCrypto.encrypt(plaintext, key, 8L);
        KeyGenerator otherGenerator = KeyGenerator.getInstance("AES");
        otherGenerator.init(256);
        expectSecurityFailure(wrongKeyEnvelope, otherGenerator.generateKey(),
                "unknown Keystore key must fail decryption");

        System.out.println("ok");
    }
}
