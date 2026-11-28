package com.r.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.r.model.Instruction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class MachineCodeEncoderTest {

    private static final Path SPEC_TEST_FILE = Path.of("tests/spec_test.uvm");
    private static final int EXPECTED_TOTAL_BYTES = 24;

    @Test
    void encodesAllSpecificationTestsToExpectedBytes() throws IOException {
        AssemblyParser parser = new AssemblyParser();
        MachineCodeEncoder encoder = new MachineCodeEncoder();

        List<String> lines = Files.readAllLines(SPEC_TEST_FILE);
        List<Instruction> instructions = parser.parseProgram(lines);

        List<String> actualHex = instructions.stream()
                .map(encoder::encodeInstruction)
                .map(encoder::formatBytes)
                .toList();

        List<String> expectedHex = List.of(
                "0x48, 0x0E, 0x00, 0x00, 0x00, 0x00",
                "0x03, 0x00, 0x00, 0x00, 0x00, 0x00",
                "0x5F, 0x08, 0x00, 0x00, 0x00, 0x00",
                "0x2C, 0x03, 0x00, 0x00, 0xD6, 0x03");

        assertEquals(expectedHex, actualHex);
        assertEquals(EXPECTED_TOTAL_BYTES, encoder.encodeProgram(instructions).length);
    }
}