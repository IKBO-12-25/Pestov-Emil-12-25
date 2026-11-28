package com.r.interpreter;

import com.r.assembler.MachineCodeEncoder;
import java.util.Arrays;

public final class UvmMemory {
    public static final int DEFAULT_DATA_SIZE = 4096;

    private static final int MIN_ADDRESS = 0;
    private static final int ZERO_REMAINDER = 0;

    private final byte[] instructionMemory;
    private final long[] dataMemory;

    /**
     * Создаёт память УВМ с загруженным бинарным кодом программы.
     */
    public UvmMemory(byte[] programBytes, int dataSize) {
        if (programBytes.length % MachineCodeEncoder.INSTRUCTION_SIZE != ZERO_REMAINDER) {
            throw new IllegalArgumentException(
                    "Program binary size must be a multiple of 6 bytes");
        }
        this.instructionMemory = Arrays.copyOf(programBytes, programBytes.length);
        this.dataMemory = new long[dataSize];
    }

    /**
     * Возвращает количество команд в памяти команд.
     */
    public int instructionCount() {
        return instructionMemory.length / MachineCodeEncoder.INSTRUCTION_SIZE;
    }

    /**
     * Считывает 6 байтов команды по её индексу.
     */
    public byte[] fetchInstructionBytes(int instructionIndex) {
        int start = instructionIndex * MachineCodeEncoder.INSTRUCTION_SIZE;
        int end = start + MachineCodeEncoder.INSTRUCTION_SIZE;
        return Arrays.copyOfRange(instructionMemory, start, end);
    }

    /**
     * Читает значение из памяти данных по указанному адресу.
     */
    public long readData(int address) {
        validateAddress(address);
        return dataMemory[address];
    }

    /**
     * Записывает значение в память данных по указанному адресу.
     */
    public void writeData(int address, long value) {
        validateAddress(address);
        dataMemory[address] = value;
    }

    /**
     * Возвращает размер памяти данных.
     */
    public int dataSize() {
        return dataMemory.length;
    }

    private void validateAddress(int address) {
        if (address < MIN_ADDRESS || address >= dataMemory.length) {
            throw new IllegalArgumentException(
                    "Data memory address out of bounds: " + address);
        }
    }
}