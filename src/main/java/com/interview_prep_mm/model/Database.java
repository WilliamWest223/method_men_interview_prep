package com.interview_prep_mm.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;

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

    /** Classpath anchors (leading slash = classpath root). Files must exist under {@code src/test/resources/json/}. */
    public static final String CLASSPATH_USERS = "/json/users.json";
    public static final String CLASSPATH_QUESTIONS = "/json/questions.json";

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
     * @param classpathResource classpath resource for tests (e.g. {@link #CLASSPATH_USERS})
     */
    public static BufferedReader getReaderFromFile(String relativePath, String classpathResource) {
        try {
            if (isJUnitTest()) {
                InputStream in = Database.class.getResourceAsStream(classpathResource);
                if (in == null) {
                    throw new IllegalStateException("Missing test resource: " + classpathResource);
                }
                return new BufferedReader(new InputStreamReader(in));
            }
            return new BufferedReader(new FileReader(relativePath));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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
