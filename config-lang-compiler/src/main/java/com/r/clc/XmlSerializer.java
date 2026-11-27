package com.r.clc;

import java.util.List;
import java.util.Map;

public class XmlSerializer {

    private static final String INDENT_UNIT = "  ";
    private static final int INITIAL_DEPTH = 1;

    /**
     * Преобразует корневой объект конфигурации в XML-документ.
     */
    public String serialize(Object root) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<config>\n");
        if (root != null) {
            appendValue(sb, root, INITIAL_DEPTH);
        }
        sb.append("</config>\n");
        return sb.toString();
    }

    /**
     * Рекурсивно добавляет XML-представление значения с нужным отступом.
     */
    private void appendValue(StringBuilder sb, Object value, int depth) {
        if (value instanceof Map<?, ?> map) {
            appendMap(sb, map, depth);
        } else if (value instanceof List<?> list) {
            appendList(sb, list, depth);
        } else if (value instanceof Number) {
            appendSimpleTag(sb, "number", value.toString(), depth);
        } else {
            appendSimpleTag(sb, "string", escapeXml(value.toString()), depth);
        }
    }

    /**
     * Сериализует словарь в тег dict с вложенными элементами entry.
     */
    private void appendMap(StringBuilder sb, Map<?, ?> map, int depth) {
        String indent = INDENT_UNIT.repeat(depth);
        sb.append(indent).append("<dict>\n");
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = escapeXml(entry.getKey().toString());
            String entryIndent = INDENT_UNIT.repeat(depth + INITIAL_DEPTH);
            sb.append(entryIndent).append("<entry key=\"").append(key).append("\">\n");
            appendValue(sb, entry.getValue(), depth + INITIAL_DEPTH + INITIAL_DEPTH);
            sb.append(entryIndent).append("</entry>\n");
        }
        sb.append(indent).append("</dict>\n");
    }

    /**
     * Сериализует массив в тег array с вложенными элементами item.
     */
    private void appendList(StringBuilder sb, List<?> list, int depth) {
        String indent = INDENT_UNIT.repeat(depth);
        sb.append(indent).append("<array>\n");
        for (Object item : list) {
            String itemIndent = INDENT_UNIT.repeat(depth + INITIAL_DEPTH);
            sb.append(itemIndent).append("<item>\n");
            appendValue(sb, item, depth + INITIAL_DEPTH + INITIAL_DEPTH);
            sb.append(itemIndent).append("</item>\n");
        }
        sb.append(indent).append("</array>\n");
    }

    /**
     * Добавляет простой XML-тег с текстовым содержимым.
     */
    private void appendSimpleTag(StringBuilder sb, String tag, String content, int depth) {
        String indent = INDENT_UNIT.repeat(depth);
        sb.append(indent)
                .append("<").append(tag).append(">")
                .append(content)
                .append("</").append(tag).append(">\n");
    }

    /**
     * Экранирует специальные символы XML.
     */
    private String escapeXml(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}