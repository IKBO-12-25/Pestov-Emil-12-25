package com.r.interpreter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.r.assembler.AssemblyParser;
import com.r.assembler.MachineCodeEncoder;
import com.r.model.Instruction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class VectorTaskTest {

    private static final Path BASIC_PROGRAM = Path.of("tests/task_vectors_basic.uvm");
    private static final Path EDGE_PROGRAM = Path.of("tests/task_vectors_edge.uvm");
    private static final Path MASKS_PROGRAM = Path.of("tests/task_vectors_masks.uvm");

    private static final int DEFAULT_BASE = 100;
    private static final int MASKS_BASE = 300;
    private static final int START_INDEX = 0;
    private static final int OFFSET_LAST = 1;

    private static final long[] EXPECTED_BASIC = {32L, 30L, 31L, 32L, 31L, 64L};
    private static final long[] EXPECTED_EDGE = {0L, 42L, 0L, 1073741824L, 65535L, 0L};
    private static final long[] EXPECTED_MASKS = {256L, 256L, 61728L, 1023L, 8L, 18L};

    @Test
    void executesBasicVectorShiftTask() throws IOException {
        verifyVectorProgram(BASIC_PROGRAM, DEFAULT_BASE, EXPECTED_BASIC);
    }

    @Test
    void executesEdgeCaseVectorShiftTask() throws IOException {
        verifyVectorProgram(EDGE_PROGRAM, DEFAULT_BASE, EXPECTED_EDGE);
    }

    @Test
    void executesBitmaskVectorShiftTask() throws IOException {
        verifyVectorProgram(MASKS_PROGRAM, MASKS_BASE, EXPECTED_MASKS);
    }

    private void verifyVectorProgram(Path programPath, int baseAddress, long[] expected)
            throws IOException {
        UvmMemory memory = assembleAndRun(programPath);
        int endAddress = baseAddress + expected.length - OFFSET_LAST;

        XmlMemoryDumper dumper = new XmlMemoryDumper();
        String xml = dumper.formatXml(memory, baseAddress, endAddress);

        for (int i = START_INDEX; i < expected.length; i++) {
            int address = baseAddress + i;
            assertEquals(expected[i], memory.readData(address));
            String expectedTag = String.format(
                    "<cell address=\"%d\">%d</cell>", address, expected[i]);
            assertTrue(xml.contains(expectedTag));
        }
    }

    private UvmMemory assembleAndRun(Path programPath) throws IOException {
        AssemblyParser parser = new AssemblyParser();
        MachineCodeEncoder encoder = new MachineCodeEncoder();
        List<Instruction> instructions = parser.parseProgram(
                Files.readAllLines(programPath));
        byte[] binary = encoder.encodeProgram(instructions);

        UvmMemory memory = new UvmMemory(binary, UvmMemory.DEFAULT_DATA_SIZE);
        UvmInterpreter interpreter = new UvmInterpreter();
        interpreter.execute(memory);
        return memory;
    }
}