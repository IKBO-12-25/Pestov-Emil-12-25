package com.r.assembler;

import com.r.model.Instruction;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AssemblyParser {
    private static final long MIN_UNSIGNED = 0L;
    private static final long MAX_CONST = 0xFFFFFFFFL;
    private static final long MAX_ADDRESS = (1L << 30) - 1L;
    private static final long MAX_OFFSET = (1L << 15) - 1L;
    private static final int GROUP_FIRST = 1;
    private static final int GROUP_SECOND = 2;
    private static final int COMMENT_NOT_FOUND = -1;
    private static final int LINE_INDEX_START = 0;
    private static final int LINE_OFFSET = 1;
    private static final char COMMENT_PREFIX = '#';

    private static final Pattern LOAD_CONST_PATTERN = Pattern.compile(
            "^stack\\s*=\\s*(\\d+)$");
    private static final Pattern READ_MEMORY_PATTERN = Pattern.compile(
            "^stack\\s*=\\s*mem\\[\\s*stack\\s*]$");
    private static final Pattern WRITE_MEMORY_PATTERN = Pattern.compile(
            "^mem\\[\\s*(\\d+)\\s*]\\s*=\\s*stack$");
    private static final Pattern SHIFT_RIGHT_PATTERN = Pattern.compile(
            "^mem\\[\\s*stack\\s*\\+\\s*(\\d+)\\s*]\\s*=\\s*stack\\s*>>>\\s*mem\\[\\s*(\\d+)\\s*]$");

    /**
     * Разбирает список строк исходного кода в список промежуточных команд.
     */
    public List<Instruction> parseProgram(List<String> lines) {
        List<Instruction> instructions = new ArrayList<>();
        for (int i = LINE_INDEX_START; i < lines.size(); i++) {
            String cleaned = stripComment(lines.get(i)).trim();
            if (!cleaned.isEmpty()) {
                instructions.add(parseLine(cleaned, i + LINE_OFFSET));
            }
        }
        return instructions;
    }

    private String stripComment(String line) {
        int commentIdx = line.indexOf(COMMENT_PREFIX);
        if (commentIdx == COMMENT_NOT_FOUND) {
            return line;
        }
        return line.substring(LINE_INDEX_START, commentIdx);
    }

    private Instruction parseLine(String line, int lineNumber) {
        Matcher loadMatcher = LOAD_CONST_PATTERN.matcher(line);
        if (loadMatcher.matches()) {
            long value = parseRange(
                    loadMatcher.group(GROUP_FIRST), MAX_CONST, "B", lineNumber);
            return new Instruction.LoadConst(value);
        }
        if (READ_MEMORY_PATTERN.matcher(line).matches()) {
            return new Instruction.ReadMemory();
        }
        return parseMemoryAndAlu(line, lineNumber);
    }

    private Instruction parseMemoryAndAlu(String line, int lineNumber) {
        Matcher writeMatcher = WRITE_MEMORY_PATTERN.matcher(line);
        if (writeMatcher.matches()) {
            long address = parseRange(
                    writeMatcher.group(GROUP_FIRST), MAX_ADDRESS, "B", lineNumber);
            return new Instruction.WriteMemory(address);
        }
        Matcher shiftMatcher = SHIFT_RIGHT_PATTERN.matcher(line);
        if (shiftMatcher.matches()) {
            long offset = parseRange(
                    shiftMatcher.group(GROUP_FIRST), MAX_OFFSET, "C", lineNumber);
            long address = parseRange(
                    shiftMatcher.group(GROUP_SECOND), MAX_ADDRESS, "B", lineNumber);
            return new Instruction.ShiftRight(address, offset);
        }
        throw new IllegalArgumentException(
                "Syntax error at line " + lineNumber + ": " + line);
    }

    private long parseRange(
            String token, long maxValue, String fieldName, int lineNumber) {
        long value = Long.parseLong(token);
        if (value < MIN_UNSIGNED || value > maxValue) {
            throw new IllegalArgumentException(
                    "Field " + fieldName + " out of range at line " + lineNumber);
        }
        return value;
    }
}