package com.r.clc;

import com.r.parser.ConfigLangLexer;
import com.r.parser.ConfigLangParser;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class ConfigTranslator {

    private final XmlSerializer serializer = new XmlSerializer();

    /**
     * Выполняет лексический, синтаксический разбор и трансляцию текста в XML.
     */
    public String translate(String source) {
        BaseErrorListener errorListener = createErrorListener();

        ConfigLangLexer lexer = new ConfigLangLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ConfigLangParser parser = new ConfigLangParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);

        ConfigLangParser.ProgramContext tree = parser.program();
        ConfigEvaluator evaluator = new ConfigEvaluator();
        Object model = evaluator.visit(tree);
        return serializer.serialize(model);
    }

    /**
     * Создаёт обработчик синтаксических и лексических ошибок ANTLR.
     */
    private BaseErrorListener createErrorListener() {
        return new BaseErrorListener() {
            @Override
            public void syntaxError(
                    Recognizer<?, ?> recognizer,
                    Object offendingSymbol,
                    int line,
                    int charPositionInLine,
                    String msg,
                    RecognitionException e
            ) {
                String error = String.format(
                        "Синтаксическая ошибка [%d:%d]: %s",
                        line,
                        charPositionInLine,
                        msg
                );
                throw new ConfigException(error);
            }
        };
    }
}