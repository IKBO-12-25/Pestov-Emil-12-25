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

class UvmInterpreterTest {

    private static final Path COPY_ARRAY_PROGRAM = Path.of("tests/copy_array.uvm");
    private static final int SOURCE_START = 10;
    private static final int DEST_START = 20;
    private static final int DEST_END = 24;
    private static final int ARRAY_LENGTH = 5;
    private static final int START_INDEX = 0;

    @Test
    void copiesArrayBetweenMemoryRegionsAndDumpsXml() throws IOException {
        AssemblyParser parser = new AssemblyParser();
        MachineCodeEncoder encoder = new MachineCodeEncoder();
        List<Instruction> instructions = parser.parseProgram(
                Files.readAllLines(COPY_ARRAY_PROGRAM));
        byte[] binary = encoder.encodeProgram(instructions);

        UvmMemory memory = new UvmMemory(binary, UvmMemory.DEFAULT_DATA_SIZE);
        UvmInterpreter interpreter = new UvmInterpreter();
        interpreter.execute(memory);

        for (int i = START_INDEX; i < ARRAY_LENGTH; i++) {
            assertEquals(
                    memory.readData(SOURCE_START + i),
                    memory.readData(DEST_START + i));
        }

        XmlMemoryDumper dumper = new XmlMemoryDumper();
        String xml = dumper.formatXml(memory, DEST_START, DEST_END);
        assertTrue(xml.contains("<cell address=\"20\">11</cell>"));
        assertTrue(xml.contains("<cell address=\"24\">55</cell>"));
    }
}