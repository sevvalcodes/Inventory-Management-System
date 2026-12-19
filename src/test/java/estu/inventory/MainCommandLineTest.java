package estu.inventory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Main.run(): exit codes, and which text goes to stdout and which to stderr.
 */
class MainCommandLineTest {

    @TempDir
    Path tempDir;

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;

    @BeforeEach
    void redirectStreams() {
        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        System.setErr(new PrintStream(err));
    }

    @AfterEach
    void restoreStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    private void typeInput(String text) {
        System.setIn(new ByteArrayInputStream(text.getBytes()));
    }

    // ---------- --help / --version ----------

    @Test
    void help_exitCode0_usageOnStdout_nothingOnStderr() {
        int code = Main.run(new String[]{"--help"});

        assertEquals(0, code);
        assertTrue(out.toString().contains("Usage:"));
        assertTrue(out.toString().contains("--data-dir"));
        assertEquals("", err.toString());
    }

    @Test
    void version_exitCode0_versionOnStdout_nothingOnStderr() {
        int code = Main.run(new String[]{"--version"});

        assertEquals(0, code);
        assertTrue(out.toString().contains(CommandLineOptions.VERSION));
        assertEquals("", err.toString());
    }

    // ---------- wrong usage ----------

    @Test
    void unknownOption_exitCode2_errorAndUsageOnStderr_nothingOnStdout() {
        int code = Main.run(new String[]{"--bogus"});

        assertEquals(2, code);
        assertTrue(err.toString().contains("Unknown argument: --bogus"));
        assertTrue(err.toString().contains("Usage:"));
        assertEquals("", out.toString());
    }

    @Test
    void dataDirWithoutValue_exitCode2() {
        assertEquals(2, Main.run(new String[]{"--data-dir"}));
        assertTrue(err.toString().contains("needs a folder name"));
    }

    // ---------- normal run ----------

    @Test
    void normalRun_withDataDir_exitCode0_andSavesToThatFolder() {
        Path dataDir = tempDir.resolve("my-data");
        typeInput("6\n");

        int code = Main.run(new String[]{"--data-dir", dataDir.toString()});

        assertEquals(0, code);
        assertTrue(out.toString().contains("Goodbye!"));
        assertEquals("", err.toString());
        assertTrue(Files.exists(dataDir.resolve("products.csv")));
        assertTrue(Files.exists(dataDir.resolve("suppliers.csv")));
        assertTrue(Files.exists(dataDir.resolve("movements.csv")));
    }

    @Test
    void errorInsideTheMenu_goesToStderr() {
        // 1 = Product Management, 4 = Delete Product, 99 = an ID that does not exist, 6 = Exit
        typeInput("1\n4\n99\n6\n");

        int code = Main.run(new String[]{"--data-dir", tempDir.toString()});

        assertEquals(0, code);
        assertTrue(err.toString().contains("Error: Product not found."));
        assertFalse(out.toString().contains("Product not found."));
    }

    @Test
    void invalidMenuOption_goesToStderr() {
        typeInput("9\n6\n");

        Main.run(new String[]{"--data-dir", tempDir.toString()});

        assertTrue(err.toString().contains("Invalid option!"));
        assertFalse(out.toString().contains("Invalid option!"));
    }

    @Test
    void closedInput_endsNormallyWithExitCode0() {
        typeInput(""); // nothing to read: the input is closed

        int code = Main.run(new String[]{"--data-dir", tempDir.toString()});

        assertEquals(0, code);
        assertTrue(out.toString().contains("Input closed"));
    }
}
