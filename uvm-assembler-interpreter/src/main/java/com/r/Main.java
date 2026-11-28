package com.r;

import com.r.assembler.AssemblyParser;
import com.r.assembler.CliArguments;
import com.r.assembler.MachineCodeEncoder;
import com.r.model.Instruction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        CliArguments cli = CliArguments.parse(args);
        List<String> lines = Files.readAllLines(cli.inputPath());
        AssemblyParser parser = new AssemblyParser();
        List<Instruction> instructions = parser.parseProgram(lines);

        MachineCodeEncoder encoder = new MachineCodeEncoder();
        byte[] binary = encoder.encodeProgram(instructions);
        writeBinary(cli.outputPath(), binary);

        System.out.println("Assembled instructions: " + instructions.size());
        if (cli.testMode()) {
            printMachineCode(instructions, encoder);
        }
    }

    private static void writeBinary(Path outputPath, byte[] binary) throws IOException {
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(outputPath, binary);
    }

    private static void printMachineCode(
            List<Instruction> instructions, MachineCodeEncoder encoder) {
        for (Instruction instruction : instructions) {
            byte[] encoded = encoder.encodeInstruction(instruction);
            System.out.println(encoder.formatBytes(encoded));
        }
    }
}