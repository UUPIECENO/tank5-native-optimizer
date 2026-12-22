package android.content;

import java.io.File;

/** Minimal test double for the Android app-private save directory. */
public abstract class Context {
    public abstract File getNoBackupFilesDir();
}
