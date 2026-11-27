package com.r.clc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    private static final String SHORT_INPUT_FLAG = "-i";
    private static final String LONG_INPUT_FLAG = "--input";
    private static final int INDEX_STEP = 1;
    private static final int EXIT_ERROR = 1;

    /**
     * Запускает чтение файла по ключу командной строки и выводит XML в stdout.
     */
    public static void main(String[] args) {
        try {
            Path inputPath = parseInputPath(args);
            String source = Files.readString(inputPath, StandardCharsets.UTF_8);
            ConfigTranslator translator = new ConfigTranslator();
            System.out.print(translator.translate(source));
        } catch (ConfigException | IOException ex) {
            System.err.println("Ошибка: " + ex.getMessage());
            System.exit(EXIT_ERROR);
        }
    }

    /**
     * Извлекает путь к входному файлу из аргументов командной строки.
     */
    private static Path parseInputPath(String[] args) {
        for (int i = 0; i < args.length; i++) {
            boolean isFlag = SHORT_INPUT_FLAG.equals(args[i])
                    || LONG_INPUT_FLAG.equals(args[i]);
            if (isFlag && i + INDEX_STEP < args.length) {
                return Path.of(args[i + INDEX_STEP]);
            }
        }
        throw new ConfigException("Укажите путь к входному файлу: -i <path>");
    }
}