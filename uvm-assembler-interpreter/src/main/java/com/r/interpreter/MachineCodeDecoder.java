package com.r.interpreter;

import com.r.assembler.MachineCodeEncoder;
import com.r.model.Instruction;

public final class MachineCodeDecoder {

    private static final int START_INDEX = 0;
    private static final int BITS_PER_BYTE = 8;
    private static final int SHIFT_FIELD_B = 3;
    private static final int SHIFT_FIELD_C = 33;
    private static final long OPCODE_MASK = 0x7L;
    private static final long CONST_MASK = 0xFFFFFFFFL;
    private static final long ADDRESS_MASK = (1L << 30) - 1L;
    private static final long OFFSET_MASK = (1L << 15) - 1L;

    /**
     * Декодирует 6 байтов команды little-endian в объект {@link Instruction}.
     */
    public Instruction decodeInstruction(byte[] bytes) {
        if (bytes.length != MachineCodeEncoder.INSTRUCTION_SIZE) {
            throw new IllegalArgumentException(
                    "Expected 6 bytes per instruction, got " + bytes.length);
        }
        long bits = unpackBits(bytes);
        int opcode = (int) (bits & OPCODE_MASK);
        return switch (opcode) {
            case Instruction.LoadConst.OPCODE ->
                    new Instruction.LoadConst((bits >>> SHIFT_FIELD_B) & CONST_MASK);
            case Instruction.ReadMemory.OPCODE ->
                    new Instruction.ReadMemory();
            case Instruction.WriteMemory.OPCODE ->
                    new Instruction.WriteMemory((bits >>> SHIFT_FIELD_B) & ADDRESS_MASK);
            case Instruction.ShiftRight.OPCODE -> new Instruction.ShiftRight(
                    (bits >>> SHIFT_FIELD_B) & ADDRESS_MASK,
                    (bits >>> SHIFT_FIELD_C) & OFFSET_MASK);
            default -> throw new IllegalArgumentException("Unknown opcode: " + opcode);
        };
    }

    private long unpackBits(byte[] bytes) {
        long bits = START_INDEX;
        for (int i = START_INDEX; i < MachineCodeEncoder.INSTRUCTION_SIZE; i++) {
            bits |= Byte.toUnsignedLong(bytes[i]) << (i * BITS_PER_BYTE);
        }
        return bits;
    }
}