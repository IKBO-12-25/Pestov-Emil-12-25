package com.r.model;

public sealed interface Instruction
        permits Instruction.LoadConst,
        Instruction.ReadMemory,
        Instruction.WriteMemory,
        Instruction.ShiftRight {

    /**
     * Возвращает код операции (поле A).
     */
    int opcode();

    /**
     * Форматирует поля команды в текстовый вид для режима тестирования.
     */
    String formatFields();

    /**
     * Команда загрузки константы на стек (A=0, B=константа).
     */
    record LoadConst(long value) implements Instruction {
        public static final int OPCODE = 0;

        @Override
        public int opcode() {
            return OPCODE;
        }

        @Override
        public String formatFields() {
            return String.format("A=%d, B=%d", OPCODE, value);
        }
    }

    /**
     * Команда чтения значения из памяти по адресу с вершины стека (A=3).
     */
    record ReadMemory() implements Instruction {
        public static final int OPCODE = 3;

        @Override
        public int opcode() {
            return OPCODE;
        }

        @Override
        public String formatFields() {
            return String.format("A=%d", OPCODE);
        }
    }

    /**
     * Команда записи значения со стека в память по адресу B (A=7, B=адрес).
     */
    record WriteMemory(long address) implements Instruction {
        public static final int OPCODE = 7;

        @Override
        public int opcode() {
            return OPCODE;
        }

        @Override
        public String formatFields() {
            return String.format("A=%d, B=%d", OPCODE, address);
        }
    }

    /**
     * Команда побитового логического сдвига вправо (A=4, B=адрес, C=смещение).
     */
    record ShiftRight(long address, long offset) implements Instruction {
        public static final int OPCODE = 4;

        @Override
        public int opcode() {
            return OPCODE;
        }

        @Override
        public String formatFields() {
            return String.format("A=%d, B=%d, C=%d", OPCODE, address, offset);
        }
    }
}