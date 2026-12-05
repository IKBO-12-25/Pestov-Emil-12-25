package com.r.assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.r.model.Instruction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class AssemblyParserTest {

    private static final Path SPEC_TEST_FILE = Path.of("tests/spec_test.uvm");

    @Test
    void parsesAllSpecificationCommands() throws IOException {
        AssemblyParser parser = new AssemblyParser();
        List<String> lines = Files.readAllLines(SPEC_TEST_FILE);
        List<Instruction> actual = parser.parseProgram(lines);

        List<String> formatted = actual.stream()
                .map(Instruction::formatFields)
                .toList();

        List<String> expected = List.of(
                "A=0, B=457",
                "A=3",
                "A=7, B=267",
                "A=4, B=101, C=491");

        assertEquals(expected, formatted);
    }
}