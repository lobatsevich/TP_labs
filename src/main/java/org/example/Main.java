package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.parser.TextParser;
import org.example.service.WordGroupingService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        if (args.length != 0 && args.length != 2) {
            throw new IllegalArgumentException("Укажите пути к входному и выходному файлам.");
        }
        Path input = Path.of(args.length == 0 ? "input.txt" : args[0]);
        Path output = Path.of(args.length == 0 ? "output.txt" : args[1]);

        String text = Files.readString(input);
        String result = WordGroupingService.groupByFirstLetter(TextParser.parse(text));
        Files.writeString(output, result);
        LOGGER.info("Результат записан в {}", output.toAbsolutePath());
    }
}
