package lk.vexview.engine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeNoException;

public final class LocalImagePathsTest {
    @Rule
    public final TemporaryFolder temp = new TemporaryFolder();
    private Path root;
    private Path outside;

    @Before
    public void createFolders() throws IOException {
        root = temp.newFolder("assets").toPath();
        outside = temp.newFolder("assets-sibling").toPath();
        Files.createFile(outside.resolve("secret.png"));
    }

    @Test
    public void resolvesOnlyFilesInsideImageFolder() throws IOException {
        Path nested = Files.createDirectory(root.resolve("nested"));
        Path good = Files.createFile(nested.resolve("test image.png")).toRealPath();
        String configuredRoot = root.toString();
        assertEquals(good, LocalImagePaths.resolve(configuredRoot, "[local]nested/test image.png").toPath());
        assertEquals(good, LocalImagePaths.resolve(configuredRoot, "[local]/nested/test image.png").toPath());
        assertEquals(good, LocalImagePaths.resolve(configuredRoot, "[local]nested/../nested/test image.png").toPath());
        expectRejected(configuredRoot, "[local]../assets-sibling/secret.png");
        expectRejected(configuredRoot, "[local]missing.png");
        expectRejected(configuredRoot, "nested/test image.png");
        expectRejected(configuredRoot, "[local]");
    }

    @Test
    public void rejectsLinksOutsideImageFolder() throws Exception {
        Path link = root.resolve("outside-link");
        try {
            Files.createSymbolicLink(link, outside);
        } catch (UnsupportedOperationException | SecurityException | IOException exception) {
            if (!System.getProperty("os.name").startsWith("Windows")) {
                assumeNoException("Cannot create a symbolic link", exception);
            }
            Process junction = new ProcessBuilder("cmd.exe", "/d", "/c", "mklink", "/J", "outside-link", "..\\assets-sibling")
                    .directory(root.toFile()).start();
            assertEquals("Cannot create a directory junction", 0, junction.waitFor());
        }
        try {
            assertTrue(Files.isSameFile(link.resolve("secret.png"), outside.resolve("secret.png")));
            expectRejected(root.toString(), "[local]outside-link/secret.png");
        } finally {
            Files.delete(link);
        }
    }

    private static void expectRejected(String root, String source) {
        assertThrows(IOException.class, () -> LocalImagePaths.resolve(root, source));
    }
}
