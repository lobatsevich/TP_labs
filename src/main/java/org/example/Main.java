package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.service.CharacterService;
import org.example.service.ConsonantService;
import org.example.service.DecompressionService;

public final class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        String lines = "Первая строка\nВторая строка";
        LOGGER.info("A6, удаление (String):\n{}",
                CharacterService.transformWithString(lines, 'а', 0, 3));
        LOGGER.info("A6, удаление (Stream):\n{}",
                CharacterService.transformWithStream(lines, 'а', 0, 3));
        LOGGER.info("A6, вставка (String):\n{}",
                CharacterService.transformWithString(lines, '*', 1, 3));
        LOGGER.info("A6, вставка (Stream):\n{}",
                CharacterService.transformWithStream(lines, '*', 1, 3));

        String text = "Мама мыла раму. Рама мала.";
        LOGGER.info("A18, согласные (String): {}", ConsonantService.findWithString(text));
        LOGGER.info("A18, согласные (Stream): {}", ConsonantService.findWithStream(text));

        String compressed = "hel2owo4rld";
        LOGGER.info("C6, распаковка (String): {}",
                DecompressionService.decompressWithString(compressed));
        LOGGER.info("C6, распаковка (Stream): {}",
                DecompressionService.decompressWithStream(compressed));
    }
}
