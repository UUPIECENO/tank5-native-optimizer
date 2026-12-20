package dev.nxnative.android;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Local, deterministic quest state for Rainport's first branching mission.
 *
 * This model does not grant currency or claim global authority. The Android
 * game can persist encode() through its existing encrypted local save vault.
 */
public final class RainportMissingSevenMission {
    private static final int SAVE_MAGIC = 0x4E45374D; // "NE7M"
    private static final int SAVE_VERSION = 1;
    private static final int MAX_RECEIPTS = 64;
    private static final int MAX_EVENT_ID_LENGTH = 128;

    public enum Evidence {
        RELAY_LOG(true),
        CARGO_MANIFEST(true),
        PATIENT_RECORD(true),
        FISHING_ID(false),
        NIGHT_SHIFT_TESTIMONY(false);

        private final boolean core;

        Evidence(boolean core) {
            this.core = core;
        }

        public boolean isCore() {
            return core;
        }
    }

    public enum Ending {
        BROADCAST_TO_DISTRICT,
        HAND_TO_CLINIC,
        SELL_TO_UNDERGROUND_ARCHIVIST,
        KEEP_SEALED
    }

    public enum Phase {
        INVESTIGATING,
        PLATFORM_REVEALED,
        RESOLVED
    }

    private final EnumSet<Evidence> evidence = EnumSet.noneOf(Evidence.class);
    private final Map<String, Evidence> eventReceipts = new TreeMap<>();
    private Ending ending;

    /**
     * Records one evidence receipt. Replaying the same event is idempotent;
     * reusing an event ID for different evidence is rejected.
     *
     * @return true only when this call adds a new event receipt.
     */
    public boolean recordEvidence(String eventId, Evidence item) {
        String id = requireEventId(eventId);
        if (item == null) throw new IllegalArgumentException("evidence is required");
        if (ending != null) throw new IllegalStateException("mission is already resolved");

        Evidence previous = eventReceipts.get(id);
        if (previous != null) {
            if (previous != item) {
                throw new IllegalArgumentException("event ID was reused for different evidence");
            }
            return false;
        }
        if (eventReceipts.size() >= MAX_RECEIPTS) {
            throw new IllegalStateException("mission evidence receipt limit reached");
        }

        eventReceipts.put(id, item);
        evidence.add(item);
        return true;
    }

    public boolean isPlatformRevealed() {
        return getCoreEvidenceCount() > 0;
    }

    public int getCoreEvidenceCount() {
        int count = 0;
        for (Evidence item : evidence) if (item.isCore()) count++;
        return count;
    }

    public int getEvidenceCount() {
        return evidence.size();
    }

    public boolean hasEvidence(Evidence item) {
        return item != null && evidence.contains(item);
    }

    public Set<Evidence> getEvidenceSnapshot() {
        return Collections.unmodifiableSet(EnumSet.copyOf(evidence));
    }

    public Phase getPhase() {
        if (ending != null) return Phase.RESOLVED;
        return isPlatformRevealed() ? Phase.PLATFORM_REVEALED : Phase.INVESTIGATING;
    }

    public Ending getEnding() {
        return ending;
    }

    /**
     * Commits one of the four local story outcomes after at least one core clue
     * reveals platform 09. Story consequences are exposed as simple queries.
     */
    public void resolve(Ending selectedEnding) {
        if (selectedEnding == null) throw new IllegalArgumentException("ending is required");
        if (ending != null) throw new IllegalStateException("mission already has an ending");
        if (!isPlatformRevealed()) {
            throw new IllegalStateException("platform 09 is still undiscovered");
        }
        ending = selectedEnding;
    }

    public boolean doesNightMarketDiscussTheBroadcast() {
        return ending == Ending.BROADCAST_TO_DISTRICT;
    }

    public boolean doesClinicUnlockPatientFollowUp() {
        return ending == Ending.HAND_TO_CLINIC;
    }

    public boolean doesUndergroundArchivistTrustPlayer() {
        return ending == Ending.SELL_TO_UNDERGROUND_ARCHIVIST;
    }

    public boolean isOriginalEvidenceKeptPrivate() {
        return ending == Ending.KEEP_SEALED;
    }

    public int getRecordedEventCount() {
        return eventReceipts.size();
    }

    /** Stable binary representation suitable for the encrypted local save vault. */
    public byte[] encode() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(SAVE_MAGIC);
        out.writeInt(SAVE_VERSION);
        out.writeByte(ending == null ? -1 : ending.ordinal());
        out.writeByte(eventReceipts.size());
        for (Map.Entry<String, Evidence> entry : eventReceipts.entrySet()) {
            out.writeUTF(entry.getKey());
            out.writeByte(entry.getValue().ordinal());
        }
        out.flush();
        return bytes.toByteArray();
    }

    public static RainportMissingSevenMission decode(byte[] encoded) throws IOException {
        if (encoded == null || encoded.length < 10) {
            throw new IOException("mission save is missing or truncated");
        }
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(encoded));
        if (in.readInt() != SAVE_MAGIC) throw new IOException("mission save magic mismatch");
        if (in.readInt() != SAVE_VERSION) throw new IOException("unsupported mission save version");

        int endingOrdinal = in.readByte();
        if (endingOrdinal < -1 || endingOrdinal >= Ending.values().length) {
            throw new IOException("invalid mission ending");
        }
        int receiptCount = in.readUnsignedByte();
        if (receiptCount > MAX_RECEIPTS) throw new IOException("too many mission receipts");

        RainportMissingSevenMission mission = new RainportMissingSevenMission();
        for (int i = 0; i < receiptCount; i++) {
            String eventId = in.readUTF();
            int evidenceOrdinal = in.readUnsignedByte();
            if (evidenceOrdinal >= Evidence.values().length) {
                throw new IOException("invalid evidence type");
            }
            String id;
            try {
                id = requireEventId(eventId);
            } catch (IllegalArgumentException invalid) {
                throw new IOException("invalid evidence event ID", invalid);
            }
            Evidence item = Evidence.values()[evidenceOrdinal];
            if (mission.eventReceipts.put(id, item) != null) {
                throw new IOException("duplicate evidence event ID");
            }
            mission.evidence.add(item);
        }
        if (in.available() != 0) throw new IOException("trailing mission save data");
        if (endingOrdinal >= 0 && !mission.isPlatformRevealed()) {
            throw new IOException("resolved mission has no core evidence");
        }
        if (endingOrdinal >= 0) mission.ending = Ending.values()[endingOrdinal];
        return mission;
    }

    private static String requireEventId(String value) {
        if (value == null || value.trim().isEmpty() || value.length() > MAX_EVENT_ID_LENGTH
                || !value.equals(value.trim())) {
            throw new IllegalArgumentException("event ID must be 1-128 trimmed characters");
        }
        return value;
    }
}
