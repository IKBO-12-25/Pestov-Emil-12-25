package com.r;

import com.r.assembler.AssemblyParser;
import com.r.assembler.CliArguments;
import com.r.model.Instruction;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public final class Main {

    private Main() {}

    /**
     * Запускает ассемблер с переданными аргументами командной строки.
     */
    public static void main(String[] args) throws IOException {
        CliArguments cli = CliArguments.parse(args);
        List<String> lines = Files.readAllLines(cli.inputPath());
        AssemblyParser parser = new AssemblyParser();
        List<Instruction> instructions = parser.parseProgram(lines);
        if (cli.testMode()) {
            printIntermediateRepresentation(instructions);
        }
    }

    private static void printIntermediateRepresentation(List<Instruction> instructions) {
        for (Instruction instruction : instructions) {
            System.out.println(instruction.formatFields());
        }
    }
}