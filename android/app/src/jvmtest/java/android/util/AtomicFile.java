package android.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Minimal JVM test double for the AtomicFile contract used by the local save
 * vault. It models the base/.new/.bak recovery lifecycle, not Android internals.
 */
public final class AtomicFile {
    private final File base;
    private final File fresh;
    private final File backup;

    public AtomicFile(File base) {
        this.base = base;
        this.fresh = new File(base.getPath() + ".new");
        this.backup = new File(base.getPath() + ".bak");
    }

    public FileOutputStream startWrite() throws IOException {
        File parent = base.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("cannot create test atomic-file directory");
        }
        if (base.exists() && !base.renameTo(backup)) {
            throw new IOException("cannot stage old test atomic-file base");
        }
        return new FileOutputStream(fresh, false);
    }

    public void finishWrite(FileOutputStream output) throws IOException {
        output.close();
        if (base.exists() && !base.delete()) {
            throw new IOException("cannot replace old test atomic-file base");
        }
        if (!fresh.renameTo(base)) {
            throw new IOException("cannot commit test atomic-file fresh file");
        }
        if (backup.exists() && !backup.delete()) {
            throw new IOException("cannot clear test atomic-file backup");
        }
    }

    public void failWrite(FileOutputStream output) {
        try { output.close(); } catch (IOException ignored) { }
        if (fresh.exists()) fresh.delete();
        if (backup.exists()) {
            if (base.exists()) base.delete();
            backup.renameTo(base);
        }
    }

    public FileInputStream openRead() throws FileNotFoundException, IOException {
        if (backup.exists()) {
            if (base.exists() && !base.delete()) {
                throw new IOException("cannot clear partial test atomic-file base");
            }
            if (!backup.renameTo(base)) {
                throw new IOException("cannot restore test atomic-file backup");
            }
        }
        // Current AOSP behavior: if an incomplete .new exists alongside a
        // valid base, discard the incomplete write and return the old base.
        if (fresh.exists() && base.exists() && !fresh.delete()) {
            throw new IOException("cannot remove incomplete test atomic-file write");
        }
        return new FileInputStream(base);
    }

    public void delete() {
        if (base.exists()) base.delete();
        if (fresh.exists()) fresh.delete();
        if (backup.exists()) backup.delete();
    }
}
