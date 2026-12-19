package estu.inventory;

import java.nio.file.Path;

/**
 * The options given on the command line.
 *
 * Data folder priority: the --data-dir option, then the INVENTORY_DATA_DIR
 * environment variable, then the default folder "data".
 */
public record CommandLineOptions(boolean help, boolean version, Path dataDir) {

    public static final String VERSION = "1.0.0";
    public static final String ENV_DATA_DIR = "INVENTORY_DATA_DIR";
    public static final String DEFAULT_DATA_DIR = "data";

    /**
     * Reads the arguments.
     *
     * @param args       the command-line arguments
     * @param envDataDir value of the INVENTORY_DATA_DIR environment variable (may be null)
     * @throws IllegalArgumentException if the arguments are used in a wrong way
     */
    public static CommandLineOptions parse(String[] args, String envDataDir) {

        boolean help = false;
        boolean version = false;
        String dataDir = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            if (arg.equals("--help") || arg.equals("-h")) {
                help = true;

            } else if (arg.equals("--version")) {
                version = true;

            } else if (arg.equals("--data-dir")) {
                if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                    throw new IllegalArgumentException(
                            "Option --data-dir needs a folder name.");
                }
                dataDir = args[++i];

            } else if (arg.startsWith("--data-dir=")) {
                dataDir = arg.substring("--data-dir=".length());

            } else {
                throw new IllegalArgumentException("Unknown argument: " + arg);
            }
        }

        if (dataDir != null && dataDir.isBlank()) {
            throw new IllegalArgumentException(
                    "The data folder name cannot be empty.");
        }

        if (dataDir == null) {
            boolean envIsSet = envDataDir != null && !envDataDir.isBlank();
            dataDir = envIsSet ? envDataDir : DEFAULT_DATA_DIR;
        }

        // An invalid path throws InvalidPathException, which is also an IllegalArgumentException.
        return new CommandLineOptions(help, version, Path.of(dataDir));
    }

    public static String usage() {
        return """
                Usage: java -jar <jar-file> [options]

                Options:
                  -h, --help            Show this help message and exit.
                  --version             Show the version and exit.
                  --data-dir <folder>   Folder where the CSV data files are stored.

                Data folder: --data-dir, otherwise the %s environment
                variable, otherwise "%s".

                Exit codes: 0 success, 1 runtime error, 2 wrong usage."""
                .formatted(ENV_DATA_DIR, DEFAULT_DATA_DIR);
    }
}
