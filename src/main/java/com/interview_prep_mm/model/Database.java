package com.interview_prep_mm.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Resolves JSON data paths for the normal app vs JUnit.
 * <p>
 * When running tests, data is read from classpath resources under
 * {@code src/test/resources} and writes go to the same directory on disk
 * (typically {@code target/test-classes/json/}), so production files under
 * {@code json/} are not touched.
 * </p>
 */
public class Database extends DataConstants {

    public static boolean isJUnitTest() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            String cn = element.getClassName();
            if (cn.startsWith("org.junit.") || cn.startsWith("org.junit.jupiter.")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Opens a reader for JSON data: filesystem path in production, classpath resource in JUnit.
     *
     * @param relativePath project-relative path (e.g. {@link #USER_FILE_NAME})
     * @param classpathResource classpath resource for tests (e.g. {@link #USER_FILE_NAME_CLASSPATH})
     */
    public static BufferedReader getReaderFromFile(String relativePath, String classpathResource) {
        if (isJUnitTest()) {
            InputStream in = Database.class.getResourceAsStream(classpathResource);
            if (in == null) {
                System.err.println("Missing test resource: " + classpathResource);
                return null;
            }
            return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        Path path = Path.of(relativePath);
        if (!Files.exists(path)) {
            // First run: no data file yet. This is the only case treated as "no data".
            return null;
        }
        try {
            return Files.newBufferedReader(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadException("Cannot read data file " + path.toAbsolutePath()
                    + "; refusing to continue so it is not overwritten", e);
        }
    }

    /**
     * Copies a data file next to itself as {@code <name>.skipped-<millis>.bak}. Used when a load
     * had to skip unreadable records, so the original is still recoverable after the next save.
     *
     * @return the backup path, or null if the file does not exist
     */
    public static Path backupDataFile(String relativePath, String classpathAnchorResource) {
        Path source = Path.of(resolveWritePath(relativePath, classpathAnchorResource));
        if (!Files.exists(source)) {
            return null;
        }
        Path backup = source.resolveSibling(source.getFileName() + ".skipped-" + System.currentTimeMillis() + ".bak");
        try {
            return Files.copy(source, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataLoadException("Skipped unreadable records but could not back up " + source, e);
        }
    }

    /**
     * Resolves where to write a JSON file. In production, {@code relativePath} is used as-is.
     * In JUnit, writes to the same directory as the resolved classpath anchor (e.g.
     * {@code target/test-classes/json/}), so temp and main filenames stay in one folder.
     */
    public static String resolveWritePath(String relativePath, String classpathAnchorResource) {
        if (!isJUnitTest()) {
            return relativePath;
        }
        try {
            URL url = Database.class.getResource(classpathAnchorResource);
            if (url == null) {
                throw new IllegalStateException("Missing test resource for write anchor: " + classpathAnchorResource);
            }
            URI anchorUri = url.toURI();
            Path parent = Path.of(anchorUri).getParent();
            String fileName = Path.of(relativePath).getFileName().toString();
            return parent.resolve(fileName).toAbsolutePath().toString();
        } catch (Exception e) {
            e.printStackTrace();
            return relativePath;
        }
    }
}
