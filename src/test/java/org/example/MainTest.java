package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @Test
    void readsUtf8TextAndReplacesPreviousOutput(@TempDir Path directory) throws IOException {
        Path input = directory.resolve("исходный.txt");
        Path output = directory.resolve("результат.txt");
        Files.writeString(input, "Цикл, байт.\nБлок.");
        Files.writeString(output, "Предыдущий результат");

        Main.main(new String[]{input.toString(), output.toString()});

        assertEquals(String.join(System.lineSeparator(), " байт Блок", " Цикл"),
                Files.readString(output));
    }
}
