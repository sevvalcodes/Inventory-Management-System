package estu.inventory;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CommandLineOptionsTest {

    private static CommandLineOptions parse(String envDataDir, String... args) {
        return CommandLineOptions.parse(args, envDataDir);
    }

    // ---------- defaults ----------

    @Test
    void noArguments_usesDefaults() {
        CommandLineOptions options = parse(null);

        assertFalse(options.help());
        assertFalse(options.version());
        assertEquals(Path.of("data"), options.dataDir());
    }

    // ---------- --help and --version ----------

    @Test
    void helpOption_isRecognized() {
        assertTrue(parse(null, "--help").help());
        assertTrue(parse(null, "-h").help());
    }

    @Test
    void versionOption_isRecognized() {
        CommandLineOptions options = parse(null, "--version");

        assertTrue(options.version());
        assertFalse(options.help());
    }

    // ---------- --data-dir ----------

    @Test
    void dataDir_separateValue() {
        assertEquals(Path.of("my-data"), parse(null, "--data-dir", "my-data").dataDir());
    }

    @Test
    void dataDir_equalsSignForm() {
        assertEquals(Path.of("my-data"), parse(null, "--data-dir=my-data").dataDir());
    }

    @Test
    void dataDir_canBeCombinedWithOtherOptions() {
        CommandLineOptions options = parse(null, "--data-dir", "x", "--version");

        assertEquals(Path.of("x"), options.dataDir());
        assertTrue(options.version());
    }

    // ---------- environment variable ----------

    @Test
    void environmentVariable_isUsedWhenOptionIsMissing() {
        assertEquals(Path.of("env-data"), parse("env-data").dataDir());
    }

    @Test
    void option_winsOverEnvironmentVariable() {
        assertEquals(Path.of("cli-data"), parse("env-data", "--data-dir", "cli-data").dataDir());
    }

    @Test
    void blankEnvironmentVariable_isIgnored() {
        assertEquals(Path.of("data"), parse("   ").dataDir());
        assertEquals(Path.of("data"), parse("").dataDir());
    }

    // ---------- wrong usage ----------

    @Test
    void unknownOption_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> parse(null, "--bogus"));
        assertEquals("Unknown argument: --bogus", ex.getMessage());
    }

    @Test
    void strayWord_throws() {
        assertThrows(IllegalArgumentException.class, () -> parse(null, "hello"));
    }

    @Test
    void dataDirWithoutValue_throws() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> parse(null, "--data-dir"));
        assertEquals("Option --data-dir needs a folder name.", ex.getMessage());
    }

    @Test
    void dataDirFollowedByAnotherOption_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> parse(null, "--data-dir", "--help"));
    }

    @Test
    void emptyDataDir_throws() {
        assertThrows(IllegalArgumentException.class, () -> parse(null, "--data-dir="));
        assertThrows(IllegalArgumentException.class, () -> parse(null, "--data-dir", "  "));
    }

    // ---------- usage text and record behaviour ----------

    @Test
    void usageText_describesAllOptions() {
        String usage = CommandLineOptions.usage();

        assertTrue(usage.contains("--help"));
        assertTrue(usage.contains("--version"));
        assertTrue(usage.contains("--data-dir"));
        assertTrue(usage.contains("INVENTORY_DATA_DIR"));
    }

    @Test
    void sameArguments_giveEqualOptions() {
        assertEquals(parse(null, "--data-dir", "x"), parse(null, "--data-dir=x"));
    }
}
