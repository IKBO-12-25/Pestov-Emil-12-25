package com.r.assembler;

import com.r.model.Instruction;
import java.util.List;

public final class MachineCodeEncoder {
    public static final int INSTRUCTION_SIZE = 6;

    private static final int SHIFT_FIELD_B = 3;
    private static final int SHIFT_FIELD_C = 33;
    private static final int BITS_PER_BYTE = 8;
    private static final long BYTE_MASK = 0xFFL;
    private static final int START_INDEX = 0;

    /**
     * Кодирует список команд в единый массив байтов машинного кода.
     */
    public byte[] encodeProgram(List<Instruction> instructions) {
        byte[] result = new byte[instructions.size() * INSTRUCTION_SIZE];
        for (int i = START_INDEX; i < instructions.size(); i++) {
            byte[] encoded = encodeInstruction(instructions.get(i));
            System.arraycopy(
                    encoded,
                    START_INDEX,
                    result,
                    i * INSTRUCTION_SIZE,
                    INSTRUCTION_SIZE);
        }
        return result;
    }

    /**
     * Кодирует одну команду УВМ в 6-байтовую последовательность little-endian.
     */
    public byte[] encodeInstruction(Instruction instruction) {
        long bits = packBits(instruction);
        byte[] bytes = new byte[INSTRUCTION_SIZE];
        for (int i = START_INDEX; i < INSTRUCTION_SIZE; i++) {
            bytes[i] = (byte) ((bits >>> (i * BITS_PER_BYTE)) & BYTE_MASK);
        }
        return bytes;
    }

    /**
     * Форматирует байты команды в шестнадцатеричную строку вида спецификации.
     */
    public String formatBytes(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (int i = START_INDEX; i < bytes.length; i++) {
            if (i > START_INDEX) {
                builder.append(", ");
            }
            builder.append(String.format("0x%02X", bytes[i]));
        }
        return builder.toString();
    }

    private long packBits(Instruction instruction) {
        return switch (instruction) {
            case Instruction.LoadConst cmd ->
                    Instruction.LoadConst.OPCODE | (cmd.value() << SHIFT_FIELD_B);
            case Instruction.ReadMemory ignored ->
                    Instruction.ReadMemory.OPCODE;
            case Instruction.WriteMemory cmd ->
                    Instruction.WriteMemory.OPCODE | (cmd.address() << SHIFT_FIELD_B);
            case Instruction.ShiftRight cmd ->
                    Instruction.ShiftRight.OPCODE
                            | (cmd.address() << SHIFT_FIELD_B)
                            | (cmd.offset() << SHIFT_FIELD_C);
        };
    }
}