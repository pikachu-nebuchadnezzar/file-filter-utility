package com.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Options {

    private String outputPath = ".";
    private String prefix = "";
    private boolean append = false;
    private StatsMode statsMode = StatsMode.NONE;
    private final List<String> inputFiles = new ArrayList<>();
    private boolean help = false;

    private Options() {
    }

    public static Options parse(String[] args) {
        Options o = new Options();
        boolean endOfOptions = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (endOfOptions) {
                o.inputFiles.add(arg);
                continue;
            }

            switch (arg) {
                case "--":
                    endOfOptions = true;
                    break;
                case "-h":
                case "-help":
                    o.help = true;
                    break;
                case "-s":
                    o.statsMode = StatsMode.SHORT;
                    break;
                case "-f":
                    o.statsMode = StatsMode.FULL;
                    break;
                case "-a":
                    o.append = true;
                    break;
                case "-p":
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("option -p requires a value");
                    }
                    o.prefix = args[++i];
                    break;
                case "-o":
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("option -o requires a value");
                    }
                    o.outputPath = args[++i];
                    break;

                default:
                    if (arg.startsWith("-") && arg.length() > 1) {
                        throw new IllegalArgumentException("unknow options " + arg);
                    }
                    o.inputFiles.add(arg);
            }
        }

        return o;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public String getPrefix() {
        return prefix;
    }

    public boolean isAppend() {
        return append;
    }

    public StatsMode getStatsMode() {
        return statsMode;
    }

    public boolean isHelp() {
        return help;
    }

    public List<String> getInputFiles() {
        return Collections.unmodifiableList(inputFiles);
    }
}
