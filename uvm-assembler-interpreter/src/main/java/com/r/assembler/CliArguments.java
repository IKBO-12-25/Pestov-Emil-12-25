package com.r.assembler;

import java.nio.file.Path;

public record CliArguments(Path inputPath, Path outputPath, boolean testMode) {

    private static final int MIN_ARGS = 2;
    private static final int MAX_ARGS = 3;
    private static final int INPUT_INDEX = 0;
    private static final int OUTPUT_INDEX = 1;
    private static final int TEST_FLAG_INDEX = 2;
    private static final String TEST_FLAG_LONG = "--test";
    private static final String TEST_FLAG_SHORT = "-t";

    /**
     * Разбирает массив аргументов командной строки.
     */
    public static CliArguments parse(String[] args) {
        if (args.length < MIN_ARGS || args.length > MAX_ARGS) {
            throw new IllegalArgumentException(
                    "Usage: <inputPath> <outputPath> [--test|-t]");
        }
        boolean testMode = parseTestFlag(args);
        return new CliArguments(
                Path.of(args[INPUT_INDEX]),
                Path.of(args[OUTPUT_INDEX]),
                testMode);
    }

    private static boolean parseTestFlag(String[] args) {
        if (args.length == MIN_ARGS) {
            return false;
        }
        String flag = args[TEST_FLAG_INDEX];
        if (TEST_FLAG_LONG.equals(flag) || TEST_FLAG_SHORT.equals(flag)) {
            return true;
        }
        throw new IllegalArgumentException("Unknown flag: " + flag);
    }
}