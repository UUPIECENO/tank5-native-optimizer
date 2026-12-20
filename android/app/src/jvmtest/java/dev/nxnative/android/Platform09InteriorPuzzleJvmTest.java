package dev.nxnative.android;

import java.io.IOException;

public final class Platform09InteriorPuzzleJvmTest {
    public static void main(String[] args) throws Exception {
        startsLockedUntilAllThreeSystemsAreSolved();
        relayAndClockInputsAreDeterministic();
        memoryFragmentsAreIdempotent();
        saveRoundTripPreservesPartialProgress();
        rejectsCorruptSaveData();
        System.out.println("Platform09InteriorPuzzleJvmTest: PASS");
    }

    private static void startsLockedUntilAllThreeSystemsAreSolved() {
        Platform09InteriorPuzzle puzzle = new Platform09InteriorPuzzle();
        check(!puzzle.isTrainDoorUnlocked(), "train door must start locked");
        puzzle.toggleRelay(0);
        puzzle.toggleRelay(2);
        check(puzzle.isPowerAligned(), "relay pattern A/C must align");
        check(!puzzle.isTrainDoorUnlocked(), "power alone must not open the train door");
        for (int i = 0; i < 7; i++) puzzle.advanceClockDial();
        check(puzzle.isClockAligned(), "clock must be restored to 00:07");
        check(!puzzle.isTrainDoorUnlocked(), "clock alone must not open the train door");
        puzzle.collectMemoryFragment(0);
        puzzle.collectMemoryFragment(1);
        check(!puzzle.isTrainDoorUnlocked(), "two memory fragments are not enough");
        puzzle.collectMemoryFragment(2);
        check(puzzle.isTrainDoorUnlocked(), "all three systems must open the train door");
    }

    private static void relayAndClockInputsAreDeterministic() {
        Platform09InteriorPuzzle puzzle = new Platform09InteriorPuzzle();
        puzzle.toggleRelay(0);
        puzzle.toggleRelay(2);
        check(puzzle.isPowerAligned(), "relay A/C on and B off is the correct route");
        puzzle.toggleRelay(1);
        check(!puzzle.isPowerAligned(), "an incorrect B relay state must break alignment");
        puzzle.toggleRelay(1);
        check(puzzle.isPowerAligned(), "restoring B to off must realign power");

        for (int i = 0; i < 7; i++) puzzle.advanceClockDial();
        check(puzzle.getClockMinute() == 7 && puzzle.isClockAligned(), "clock must align at seven");
        for (int i = 0; i < 3; i++) puzzle.advanceClockDial();
        check(puzzle.getClockMinute() == 0 && !puzzle.isClockAligned(), "clock must wrap after nine");
    }

    private static void memoryFragmentsAreIdempotent() {
        Platform09InteriorPuzzle puzzle = new Platform09InteriorPuzzle();
        check(puzzle.collectMemoryFragment(0), "first fragment collection should change state");
        check(!puzzle.collectMemoryFragment(0), "repeated collection must not duplicate a fragment");
        puzzle.collectMemoryFragment(1);
        check(puzzle.getMemoryFragmentCount() == 2, "two unique fragments should be counted");
        check(!puzzle.isMemoryRestored(), "memory reconstruction needs all three fragments");
        puzzle.collectMemoryFragment(2);
        check(puzzle.isMemoryRestored(), "three unique fragments complete memory reconstruction");
    }

    private static void saveRoundTripPreservesPartialProgress() throws Exception {
        Platform09InteriorPuzzle original = new Platform09InteriorPuzzle();
        original.toggleRelay(0);
        original.advanceClockDial();
        original.advanceClockDial();
        original.collectMemoryFragment(2);
        Platform09InteriorPuzzle copy = Platform09InteriorPuzzle.decode(original.encode());
        check(copy.getRelayMask() == original.getRelayMask(), "relay state must survive save");
        check(copy.getClockMinute() == 2, "clock state must survive save");
        check(copy.hasMemoryFragment(2) && copy.getMemoryFragmentCount() == 1,
                "memory state must survive save");
        check(!copy.isTrainDoorUnlocked(), "partial saved state must remain locked");
    }

    private static void rejectsCorruptSaveData() throws Exception {
        expectIOException(() -> Platform09InteriorPuzzle.decode(null));
        expectIOException(() -> Platform09InteriorPuzzle.decode(new byte[] {1, 2, 3}));
        byte[] invalid = new Platform09InteriorPuzzle().encode();
        invalid[8] = (byte) 0xff;
        expectIOException(() -> Platform09InteriorPuzzle.decode(invalid));
    }

    private interface IoAction { void run() throws IOException; }
    private static void expectIOException(IoAction action) throws Exception {
        try { action.run(); } catch (IOException expected) { return; }
        throw new AssertionError("expected IOException");
    }
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
