package com.r.clc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConfigTranslatorTest {

    private final ConfigTranslator translator = new ConfigTranslator();

    /**
     * Проверяет разбор положительных и отрицательных вещественных чисел.
     */
    @Test
    void translatesNumbers() {
        String xml = translator.translate("({ +12.5, -0.75, 3.14 })");
        assertTrue(xml.contains("<number>12.5</number>"));
        assertTrue(xml.contains("<number>-0.75</number>"));
        assertTrue(xml.contains("<number>3.14</number>"));
    }

    /**
     * Проверяет разбор строк и экранирование символов XML.
     */
    @Test
    void translatesStringsWithEscaping() {
        String xml = translator.translate("'Hello <XML> & world'");
        assertTrue(xml.contains("<string>Hello &lt;XML&gt; &amp; world</string>"));
    }

    /**
     * Проверяет игнорирование многострочных комментариев.
     */
    @Test
    void ignoresMultilineComments() {
        String input = "|# Многострочный\nкомментарий #|\n'ok'";
        String xml = translator.translate(input);
        assertTrue(xml.contains("<string>ok</string>"));
    }

    /**
     * Проверяет вложенные словари и массивы.
     */
    @Test
    void translatesNestedStructures() {
        String input = """
            begin
                server : begin
                    host : 'localhost';
                    ports : ({ 80.0, 443.0 });
                end;
            end
            """;
        String xml = translator.translate(input);
        assertTrue(xml.contains("<entry key=\"server\">"));
        assertTrue(xml.contains("<entry key=\"host\">"));
        assertTrue(xml.contains("<string>localhost</string>"));
        assertTrue(xml.contains("<number>443.0</number>"));
    }

    /**
     * Проверяет объявление и вычисление констант на этапе трансляции.
     */
    @Test
    void evaluatesConstants() {
        String input = """
            def base_rate := 1.25
            def tags := ({ 'prod', 'eu' })
            begin
                rate : .[base_rate].;
                labels : .[tags].;
            end
            """;
        String xml = translator.translate(input);
        assertTrue(xml.contains("<number>1.25</number>"));
        assertTrue(xml.contains("<string>prod</string>"));
        assertTrue(xml.contains("<string>eu</string>"));
    }

    /**
     * Проверяет выброс исключения при обращении к необъявленной константе.
     */
    @Test
    void failsOnUnknownConstant() {
        assertThrows(ConfigException.class, () -> translator.translate(".[missing]."));
    }

    /**
     * Проверяет выброс исключения при синтаксической ошибке.
     */
    @Test
    void failsOnSyntaxError() {
        String broken = "begin key : 123 end";
        assertThrows(ConfigException.class, () -> translator.translate(broken));
    }
}