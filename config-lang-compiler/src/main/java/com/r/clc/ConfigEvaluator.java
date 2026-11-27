package com.r.clc;

import com.r.parser.ConfigLangBaseVisitor;
import com.r.parser.ConfigLangParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigEvaluator extends ConfigLangBaseVisitor<Object> {

    private static final int QUOTE_OFFSET = 1;
    private final Map<String, Object> constants = new LinkedHashMap<>();

    /**
     * Обрабатывает корневой узел программы.
     */
    @Override
    public Object visitProgram(ConfigLangParser.ProgramContext ctx) {
        for (ConfigLangParser.ConstDeclContext decl : ctx.constDecl()) {
            visit(decl);
        }
        if (ctx.value() == null) {
            return null;
        }
        return visit(ctx.value());
    }

    /**
     * Регистрирует объявленную константу.
     */
    @Override
    public Object visitConstDecl(ConfigLangParser.ConstDeclContext ctx) {
        String name = ctx.NAME().getText();
        Object value = visit(ctx.value());
        constants.put(name, value);
        return null;
    }

    /**
     * Преобразует токен числа в Double.
     */
    @Override
    public Object visitNumberValue(ConfigLangParser.NumberValueContext ctx) {
        return Double.parseDouble(ctx.NUMBER().getText());
    }

    /**
     * Извлекает содержимое строкового литерала без одинарных кавычек.
     */
    @Override
    public Object visitStringValue(ConfigLangParser.StringValueContext ctx) {
        String raw = ctx.STRING().getText();
        return raw.substring(QUOTE_OFFSET, raw.length() - QUOTE_OFFSET);
    }

    /**
     * Вычисляет элементы массива.
     */
    @Override
    public Object visitArray(ConfigLangParser.ArrayContext ctx) {
        List<Object> items = new ArrayList<>();
        for (ConfigLangParser.ValueContext valueCtx : ctx.value()) {
            items.add(visit(valueCtx));
        }
        return items;
    }

    /**
     * Вычисляет пары ключ-значение словаря.
     */
    @Override
    public Object visitDict(ConfigLangParser.DictContext ctx) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (ConfigLangParser.DictEntryContext entry : ctx.dictEntry()) {
            String key = entry.NAME().getText();
            Object value = visit(entry.value());
            map.put(key, value);
        }
        return map;
    }

    /**
     * Подставляет ранее объявленную константу по имени.
     */
    @Override
    public Object visitConstEval(ConfigLangParser.ConstEvalContext ctx) {
        String name = ctx.NAME().getText();
        if (!constants.containsKey(name)) {
            throw new ConfigException("Неизвестная константа: " + name);
        }
        return constants.get(name);
    }
}