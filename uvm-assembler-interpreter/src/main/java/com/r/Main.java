package com.r;

import com.r.assembler.AssemblyParser;
import com.r.assembler.CliArguments;
import com.r.assembler.MachineCodeEncoder;
import com.r.interpreter.InterpreterCliArguments;
import com.r.interpreter.UvmInterpreter;
import com.r.interpreter.UvmMemory;
import com.r.interpreter.XmlMemoryDumper;
import com.r.model.Instruction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public final class Main {

    private static final int MIN_ARGS = 1;
    private static final int COMMAND_INDEX = 0;
    private static final int SUBARGS_START = 1;
    private static final String MODE_ASM = "asm";
    private static final String MODE_RUN = "run";

    private Main() {
    }

    /**
     * Запускает ассемблер или интерпретатор в зависимости от первого аргумента.
     */
    public static void main(String[] args) throws IOException {
        if (args.length < MIN_ARGS) {
            throw new IllegalArgumentException(
                    "Usage: <asm|run> [arguments...]");
        }
        String mode = args[COMMAND_INDEX];
        String[] subArgs = Arrays.copyOfRange(args, SUBARGS_START, args.length);
        if (MODE_ASM.equals(mode)) {
            runAssembler(subArgs);
        } else if (MODE_RUN.equals(mode)) {
            runInterpreter(subArgs);
        } else {
            throw new IllegalArgumentException("Unknown mode: " + mode);
        }
    }

    private static void runAssembler(String[] args) throws IOException {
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

    private static void runInterpreter(String[] args) throws IOException {
        InterpreterCliArguments cli = InterpreterCliArguments.parse(args);
        byte[] binary = Files.readAllBytes(cli.binaryPath());
        UvmMemory memory = new UvmMemory(binary, UvmMemory.DEFAULT_DATA_SIZE);
        UvmInterpreter interpreter = new UvmInterpreter();
        interpreter.execute(memory);

        XmlMemoryDumper dumper = new XmlMemoryDumper();
        dumper.writeDump(memory, cli.startAddress(), cli.endAddress(), cli.dumpPath());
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