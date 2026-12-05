package com.r.interpreter;

import com.r.model.Instruction;
import java.util.ArrayDeque;
import java.util.Deque;

public final class UvmInterpreter {

    private static final int INITIAL_PC = 0;

    private final MachineCodeDecoder decoder = new MachineCodeDecoder();

    /**
     * Выполняет программу, загруженную в память команд УВМ.
     */
    public void execute(UvmMemory memory) {
        Deque<Long> stack = new ArrayDeque<>();
        int totalInstructions = memory.instructionCount();
        for (int pc = INITIAL_PC; pc < totalInstructions; pc++) {
            byte[] raw = memory.fetchInstructionBytes(pc);
            Instruction instruction = decoder.decodeInstruction(raw);
            executeInstruction(instruction, memory, stack);
        }
    }

    private void executeInstruction(
            Instruction instruction, UvmMemory memory, Deque<Long> stack) {
        switch (instruction) {
            case Instruction.LoadConst cmd -> stack.push(cmd.value());
            case Instruction.ReadMemory ignored -> executeReadMemory(memory, stack);
            case Instruction.WriteMemory cmd -> executeWriteMemory(cmd, memory, stack);
            case Instruction.ShiftRight cmd -> executeShiftRight(cmd, memory, stack);
        }
    }

    private void executeReadMemory(UvmMemory memory, Deque<Long> stack) {
        int address = Math.toIntExact(popOperand(stack));
        long value = memory.readData(address);
        stack.push(value);
    }

    private void executeWriteMemory(
            Instruction.WriteMemory cmd, UvmMemory memory, Deque<Long> stack) {
        long value = popOperand(stack);
        int address = Math.toIntExact(cmd.address());
        memory.writeData(address, value);
    }

    private void executeShiftRight(
            Instruction.ShiftRight cmd, UvmMemory memory, Deque<Long> stack) {
        long firstOperand = popOperand(stack);
        int shiftAddress = Math.toIntExact(cmd.address());
        long shiftAmount = memory.readData(shiftAddress);
        long baseAddress = popOperand(stack);
        int targetAddress = Math.toIntExact(baseAddress + cmd.offset());
        long result = firstOperand >>> shiftAmount;
        memory.writeData(targetAddress, result);
    }

    private long popOperand(Deque<Long> stack) {
        if (stack.isEmpty()) {
            throw new IllegalStateException("Stack underflow during instruction execution");
        }
        return stack.pop();
    }
}