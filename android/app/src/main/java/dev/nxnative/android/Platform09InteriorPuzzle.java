package dev.nxnative.android;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Persistent, deterministic puzzle state for the walkable Platform 09 interior.
 * All rewards are story flags; this class never grants currency or global assets.
 */
public final class Platform09InteriorPuzzle {
    private static final int MAGIC = 0x50303949; // "P09I"
    private static final int VERSION = 1;
    private static final int RELAY_TARGET = 0b101;
    private static final int MEMORY_TARGET = 0b111;

    private int relayMask;
    private int clockMinute;
    private int memoryMask;

    /** Toggles relay A/B/C. Returns true when all three match the recorded pattern. */
    public boolean toggleRelay(int index) {
        checkIndex(index);
        relayMask ^= (1 << index);
        return isPowerAligned();
    }

    /** Advances the recovered minute dial by one digit, wrapping from 9 to 0. */
    public boolean advanceClockDial() {
        clockMinute = (clockMinute + 1) % 10;
        return isClockAligned();
    }

    /** Collects a single memory fragment. Repeated collection is idempotent. */
    public boolean collectMemoryFragment(int index) {
        checkIndex(index);
        int bit = 1 << index;
        if ((memoryMask & bit) != 0) return false;
        memoryMask |= bit;
        return true;
    }

    public int getRelayMask() { return relayMask; }
    public int getClockMinute() { return clockMinute; }
    public int getMemoryFragmentCount() { return Integer.bitCount(memoryMask); }
    public boolean hasMemoryFragment(int index) {
        checkIndex(index);
        return (memoryMask & (1 << index)) != 0;
    }
    public boolean isPowerAligned() { return relayMask == RELAY_TARGET; }
    public boolean isClockAligned() { return clockMinute == 7; }
    public boolean isMemoryRestored() { return memoryMask == MEMORY_TARGET; }
    public boolean isTrainDoorUnlocked() {
        return isPowerAligned() && isClockAligned() && isMemoryRestored();
    }

    public byte[] encode() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(MAGIC);
        out.writeInt(VERSION);
        out.writeByte(relayMask);
        out.writeByte(clockMinute);
        out.writeByte(memoryMask);
        out.flush();
        return bytes.toByteArray();
    }

    public static Platform09InteriorPuzzle decode(byte[] encoded) throws IOException {
        if (encoded == null || encoded.length < 11) {
            throw new IOException("Platform 09 puzzle save is missing or truncated");
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(encoded));
        if (in.readInt() != MAGIC) throw new IOException("Platform 09 puzzle save magic mismatch");
        if (in.readInt() != VERSION) throw new IOException("Unsupported Platform 09 puzzle save version");
        int relays = in.readUnsignedByte();
        int minute = in.readUnsignedByte();
        int memories = in.readUnsignedByte();
        if (relays > 0b111 || minute > 9 || memories > 0b111 || in.available() != 0) {
            throw new IOException("Platform 09 puzzle save contains invalid values");
        }
        Platform09InteriorPuzzle puzzle = new Platform09InteriorPuzzle();
        puzzle.relayMask = relays;
        puzzle.clockMinute = minute;
        puzzle.memoryMask = memories;
        return puzzle;
    }

    private static void checkIndex(int index) {
        if (index < 0 || index > 2) throw new IllegalArgumentException("puzzle index must be 0, 1 or 2");
    }
}
