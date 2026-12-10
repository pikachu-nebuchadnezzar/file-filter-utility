package com.example;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Application {

    public int run(String[] args) {
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            printUsage();
            return 2;
        }

        if (options.isHelp()) {
            printUsage();
            return 0;
        }

        if (options.getInputFiles().isEmpty()) {
            System.err.println("Error: No input files specified.");
            printUsage();
            return 2;
        }

        if (options.getOutputPath() == null || options.getOutputPath().isEmpty()) {
            System.err.println("Error: output path must not be null or empty.");
            printUsage();
            return 2;
        }

        Path outputDir;
        try {
            outputDir = Paths.get(options.getOutputPath());
            if (Files.exists(outputDir) && !Files.isDirectory(outputDir)) {
                System.err.println("Error: output path is not a directory: "
                        + outputDir.toAbsolutePath());
                return 1;
            }
            Files.createDirectories(outputDir);
        } catch (IOException | RuntimeException e) {
            System.err.println("Error: cannot prepare output directory: " + e.getMessage());
            return 1;
        }

        FilterService service =
                new FilterService(options.getPrefix(), outputDir, options.isAppend());

        int problems = 0;
        for (String name : options.getInputFiles()) {
            Path file;

            try {
                file = Paths.get(name);
            } catch (RuntimeException e) {
                System.err.println("Warning: invalid input path \"" + name + "\"" + e.getMessage());
                problems++;
                continue;
            }

            if (!Files.exists(file)) {
                System.err.println("Warning: input file not found: " + file);
                problems++;
                continue;
            }
            if (!Files.isRegularFile(file)) {
                System.err.println("Warning: file is not a regular file, skipped: " + file);
                problems++;
                continue;
            }

            try {
                service.processFile(file);
            } catch (IOException e) {
                System.err.println("Warning: I/O error while processing " + file + ": " + e.getMessage());
                problems++;
            }
        }

        boolean closeFailed = false;
        try {
            service.close();
        } catch (IOException e) {
            System.err.println("Error: failed to finalize output files: " + e.getMessage());
            closeFailed = true;
        }

        printStatistics(service, options.getStatsMode());

        if (problems > 0) {
            System.err.println("Finished with " + problems + " warning(s); result may be incomplete.");
        }

        return closeFailed ? 1 : 0;
    }

    private void printStatistics(FilterService service, StatsMode mode) {
        if (mode == StatsMode.NONE) {
            return;
        }

        NumberStats ints = service.getIntStats();
        NumberStats floats = service.getFloatStats();
        StringStats strings = service.getStringStats();

        if (ints.getCount() == 0 && floats.getCount() == 0 && strings.getCount() == 0) {
            System.out.println("No data was processed.");
            return;
        }

        System.out.println();
        System.out.println("=== Statistics ("
                + (mode == StatsMode.SHORT ? "short" : "full") + ") ===");
        printNumberStats("Integers", ints, mode, true);
        printNumberStats("Floats", floats, mode, false);
        printStringStats("Strings", strings, mode);
    }

    private void printStringStats(String label, StringStats stats, StatsMode mode) {
        if (stats.getCount() == 0) {
            return;
        }
        System.out.println(label + ":");
        System.out.println("  count = " + stats.getCount());
        if (mode == StatsMode.FULL) {
            System.out.println("  shortest = " + stats.getMinLength());
            System.out.println("  longest  = " + stats.getMaxLength());
        }
    }

    private void printNumberStats(String label, NumberStats stats, StatsMode mode, boolean integer) {
        if (stats.getCount() == 0) {
            return;
        }
        System.out.println(label + ":");
        System.out.println("  count = " + stats.getCount());
        if (mode == StatsMode.FULL) {
            if (integer) {
                System.out.println("  min   = " + stats.getMin().toBigIntegerExact());
                System.out.println("  max   = " + stats.getMax().toBigIntegerExact());
                System.out.println("  sum   = " + stats.getSum().toBigIntegerExact());
            } else {
                System.out.println("  min   = " + stats.getMin());
                System.out.println("  max   = " + stats.getMax());
                System.out.println("  sum   = " + stats.getSum());
            }
            BigDecimal avg = stats.getSum()
                    .divide(BigDecimal.valueOf(stats.getCount()), 10, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
            System.out.println("  avg   = " + avg.toPlainString());
        }
    }

    private void printUsage() {
        System.out.println("File filter utility");
        System.out.println();
        System.out.println("Usage: java -jar util.jar [options] <input-file>...");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  -s             short statistics (only counts)");
        System.out.println("  -f             full statistics");
        System.out.println("  -a             append to existing output files");
        System.out.println("  -p <prefix>    prefix for output file names");
        System.out.println("  -o <path>      output directory (default: current directory)");
        System.out.println("  -h, --help     show this help and exit");
        System.out.println("  --             treat all following arguments as input files");
    }
}
