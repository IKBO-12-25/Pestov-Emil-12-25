package com.r.interpreter;

import java.nio.file.Path;

/**
 * Разобранные аргументы командной строки для запуска интерпретатора УВМ.
 */
public record InterpreterCliArguments(
        Path binaryPath, Path dumpPath, int startAddress, int endAddress) {

    private static final int EXPECTED_ARGS = 3;
    private static final int BINARY_INDEX = 0;
    private static final int DUMP_INDEX = 1;
    private static final int RANGE_INDEX = 2;
    private static final int RANGE_PARTS = 2;
    private static final int START_PART = 0;
    private static final int END_PART = 1;
    private static final String RANGE_DELIMITER_REGEX = "[-:]";

    /**
     * Разбирает массив аргументов командной строки интерпретатора.
     */
    public static InterpreterCliArguments parse(String[] args) {
        if (args.length != EXPECTED_ARGS) {
            throw new IllegalArgumentException(
                    "Usage: run <binaryPath> <dumpXmlPath> <start-end>");
        }
        String[] bounds = args[RANGE_INDEX].split(RANGE_DELIMITER_REGEX);
        if (bounds.length != RANGE_PARTS) {
            throw new IllegalArgumentException(
                    "Invalid range format (expected start-end): " + args[RANGE_INDEX]);
        }
        int start = Integer.parseInt(bounds[START_PART]);
        int end = Integer.parseInt(bounds[END_PART]);
        return new InterpreterCliArguments(
                Path.of(args[BINARY_INDEX]),
                Path.of(args[DUMP_INDEX]),
                start,
                end);
    }
}