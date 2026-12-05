package com.r.interpreter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class XmlMemoryDumper {

    private static final int MIN_ADDRESS = 0;

    /**
     * Генерирует XML-представление диапазона адресов памяти данных.
     */
    public String formatXml(UvmMemory memory, int startAddress, int endAddress) {
        validateRange(memory, startAddress, endAddress);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<memory>\n");
        for (int addr = startAddress; addr <= endAddress; addr++) {
            long value = memory.readData(addr);
            xml.append("  <cell address=\"")
                    .append(addr)
                    .append("\">")
                    .append(value)
                    .append("</cell>\n");
        }
        xml.append("</memory>\n");
        return xml.toString();
    }

    /**
     * Записывает XML-дамп диапазона памяти в указанный файл.
     */
    public void writeDump(
            UvmMemory memory, int startAddress, int endAddress, Path outputPath)
            throws IOException {
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String xml = formatXml(memory, startAddress, endAddress);
        Files.writeString(outputPath, xml);
    }

    private void validateRange(UvmMemory memory, int startAddress, int endAddress) {
        if (startAddress < MIN_ADDRESS
                || endAddress < startAddress
                || endAddress >= memory.dataSize()) {
            throw new IllegalArgumentException(
                    "Invalid dump range: " + startAddress + "-" + endAddress);
        }
    }
}