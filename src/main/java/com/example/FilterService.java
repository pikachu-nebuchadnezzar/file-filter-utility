package com.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FilterService implements AutoCloseable {

    private final Path outputDir;
    private final String prefix;
    private final boolean append;

    private BufferedWriter integersWriter;
    private BufferedWriter floatsWriter;
    private BufferedWriter stringsWriter;

    private final NumberStats intStats = new NumberStats();
    private final NumberStats floatStats = new NumberStats();
    private final StringStats stringStats = new StringStats();

    public FilterService(String prefix, Path outputDir, boolean append) {
        this.prefix = prefix == null ? "" : prefix;
        this.outputDir = outputDir;
        this.append = append;
    }

    public void processFile(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                processFile(line);
            }
        }
    }

    private void processFile(String line) throws IOException {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        BigInteger integer = tryParseInteger(trimmed);
        if (integer != null) {
            if (integersWriter == null) {
                integersWriter = openWriter(prefix + "integers.txt");
            }
            integersWriter.write(trimmed);
            integersWriter.newLine();
            intStats.add(new BigDecimal(integer));
            return;
        }

        BigDecimal decimal = tryParseDecimal(trimmed);
        if (decimal != null) {
            if (floatsWriter == null) {
                floatsWriter = openWriter(prefix + "floats.txt");
            }
            floatsWriter.write(trimmed);
            floatsWriter.newLine();
            floatStats.add(decimal);
            return;
        }

        if (stringsWriter == null) {
            stringsWriter = openWriter(prefix + "strings.txt");
        }
        stringsWriter.write(line);
        stringsWriter.newLine();
        stringStats.add(trimmed);
    }

    private BufferedWriter openWriter(String fileName) throws IOException {
        Path path = outputDir.resolve(fileName);
        Path parent = path.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (append) {
            return Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.APPEND, StandardOpenOption.CREATE);
        }

        return Files.newBufferedWriter(path, StandardCharsets.UTF_8);
    }

    private BigInteger tryParseInteger(String value) {
        try {
            return new BigInteger(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal tryParseDecimal(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public NumberStats getIntStats() {
        return intStats;
    }

    public NumberStats getFloatStats() {
        return floatStats;
    }

    public StringStats getStringStats() {
        return stringStats;
    }

    @Override
    public void close() throws IOException {
        IOException first = null;
        first = closeQuietly(integersWriter, first);
        integersWriter = null;
        first = closeQuietly(floatsWriter, first);
        floatsWriter = null;
        first = closeQuietly(stringsWriter, first);
        stringsWriter = null;
        if (first != null) {
            throw first;
        }
    }

    private IOException closeQuietly(BufferedWriter writer, IOException first) {
        if (writer == null) {
            return first;
        }
        try {
            writer.close();
        } catch (IOException e) {
            if (first == null) {
                return e;
            }
        }
        return first;
    }
}
