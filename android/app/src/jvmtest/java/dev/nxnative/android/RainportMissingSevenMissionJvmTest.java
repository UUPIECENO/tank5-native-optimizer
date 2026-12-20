package dev.nxnative.android;

import java.io.IOException;

/** JVM tests for the first Rainport branching story mission. */
public final class RainportMissingSevenMissionJvmTest {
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

    private static void verifyEnding(RainportMissingSevenMission.Ending ending) {
        RainportMissingSevenMission mission = new RainportMissingSevenMission();
        mission.recordEvidence("relay-" + ending.name(), RainportMissingSevenMission.Evidence.RELAY_LOG);
        mission.resolve(ending);
        check(mission.getPhase() == RainportMissingSevenMission.Phase.RESOLVED,
                "any selected ending resolves the mission");
        check(mission.getEnding() == ending, "selected ending is retained");

        check(mission.doesNightMarketDiscussTheBroadcast()
                        == (ending == RainportMissingSevenMission.Ending.BROADCAST_TO_DISTRICT),
                "only the broadcast ending changes night-market conversations");
        check(mission.doesClinicUnlockPatientFollowUp()
                        == (ending == RainportMissingSevenMission.Ending.HAND_TO_CLINIC),
                "only the clinic ending opens its patient follow-up");
        check(mission.doesUndergroundArchivistTrustPlayer()
                        == (ending == RainportMissingSevenMission.Ending.SELL_TO_UNDERGROUND_ARCHIVIST),
                "only the archivist ending earns underground trust");
        check(mission.isOriginalEvidenceKeptPrivate()
                        == (ending == RainportMissingSevenMission.Ending.KEEP_SEALED),
                "only the sealed ending keeps evidence private");
        expectIllegalState(() -> mission.resolve(ending), "ending cannot be chosen twice");
        expectIllegalState(() -> mission.recordEvidence("late-evidence",
                RainportMissingSevenMission.Evidence.FISHING_ID),
                "resolved mission cannot accept new evidence");
    }

    public static void main(String[] args) throws IOException {
        RainportMissingSevenMission mission = new RainportMissingSevenMission();
        check(mission.getPhase() == RainportMissingSevenMission.Phase.INVESTIGATING,
                "new mission begins in investigation");
        check(!mission.isPlatformRevealed(), "platform 09 is initially hidden");

        mission.recordEvidence("ambient-fish-01", RainportMissingSevenMission.Evidence.FISHING_ID);
        check(!mission.isPlatformRevealed(),
                "optional fishing evidence alone does not reveal platform 09");
        check(mission.getCoreEvidenceCount() == 0,
                "optional evidence is separate from the three core investigation routes");

        check(mission.recordEvidence("relay-event-01", RainportMissingSevenMission.Evidence.RELAY_LOG),
                "first technical clue is recorded");
        check(mission.isPlatformRevealed(),
                "one completed core evidence route reveals platform 09");
        check(mission.getPhase() == RainportMissingSevenMission.Phase.PLATFORM_REVEALED,
                "mission enters platform-revealed phase");
        check(!mission.recordEvidence("relay-event-01", RainportMissingSevenMission.Evidence.RELAY_LOG),
                "same evidence receipt replay is ignored");
        check(mission.getRecordedEventCount() == 2,
                "duplicate receipt does not increase recorded event count");

        expectIllegalArgument(() -> mission.recordEvidence(
                "relay-event-01", RainportMissingSevenMission.Evidence.CARGO_MANIFEST),
                "one event ID cannot be reused to claim different evidence");
        expectIllegalArgument(() -> mission.recordEvidence(" ", RainportMissingSevenMission.Evidence.RELAY_LOG),
                "blank event IDs are rejected");
        expectIllegalArgument(() -> mission.recordEvidence("bad-id", null),
                "missing evidence type is rejected");

        mission.recordEvidence("cargo-event-01", RainportMissingSevenMission.Evidence.CARGO_MANIFEST);
        mission.recordEvidence("clinic-event-01", RainportMissingSevenMission.Evidence.PATIENT_RECORD);
        mission.recordEvidence("night-shift-01", RainportMissingSevenMission.Evidence.NIGHT_SHIFT_TESTIMONY);
        check(mission.getCoreEvidenceCount() == 3 && mission.getEvidenceCount() == 5,
                "three investigation routes and optional life clues are all tracked");

        RainportMissingSevenMission restored = RainportMissingSevenMission.decode(mission.encode());
        check(restored.getEvidenceCount() == mission.getEvidenceCount(),
                "binary save restores evidence");
        check(restored.getRecordedEventCount() == mission.getRecordedEventCount(),
                "binary save restores idempotency receipts");
        check(restored.getPhase() == RainportMissingSevenMission.Phase.PLATFORM_REVEALED,
                "binary save restores mission phase");
        check(!restored.recordEvidence("relay-event-01", RainportMissingSevenMission.Evidence.RELAY_LOG),
                "restored event receipts remain idempotent");

        restored.resolve(RainportMissingSevenMission.Ending.BROADCAST_TO_DISTRICT);
        RainportMissingSevenMission resolved = RainportMissingSevenMission.decode(restored.encode());
        check(resolved.getEnding() == RainportMissingSevenMission.Ending.BROADCAST_TO_DISTRICT,
                "binary save restores the chosen ending");
        check(resolved.doesNightMarketDiscussTheBroadcast(),
                "broadcast ending exposes its world consequence");

        RainportMissingSevenMission fresh = new RainportMissingSevenMission();
        expectIllegalState(() -> fresh.resolve(RainportMissingSevenMission.Ending.KEEP_SEALED),
                "ending cannot be selected before core evidence reveals the platform");

        byte[] corrupt = mission.encode();
        corrupt[0] = 0;
        try {
            RainportMissingSevenMission.decode(corrupt);
            throw new AssertionError("corrupt magic must be rejected");
        } catch (IOException expected) {
            // Expected.
        }
        try {
            RainportMissingSevenMission.decode(new byte[] {1, 2, 3});
            throw new AssertionError("truncated data must be rejected");
        } catch (IOException expected) {
            // Expected.
        }

        for (RainportMissingSevenMission.Ending ending : RainportMissingSevenMission.Ending.values()) {
            verifyEnding(ending);
        }
        System.out.println("ok");
    }
}
