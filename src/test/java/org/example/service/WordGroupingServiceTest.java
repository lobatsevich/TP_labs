package org.example.service;

import org.example.parser.TextParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordGroupingServiceTest {
    private static String group(String text) {
        return WordGroupingService.groupByFirstLetter(TextParser.parse(text));
    }

    @Test
    void groupsAcrossParagraphsKeepingOriginalOrderCaseAndRepetitions() {
        String text = "Язык,   Аргумент!\tБайт.\nабзац — язык, Аргумент.";
        String expected = String.join(System.lineSeparator(),
                " Аргумент абзац Аргумент", " Байт", " Язык язык");
        assertEquals(expected, group(text));
    }

    @Test
    void ordersYoAfterYeAndBeforeZhe() {
        String expected = String.join(System.lineSeparator(), " Если", " ёж Ёлка", " Журнал");
        assertEquals(expected, group("Журнал ёж Если Ёлка"));
    }

    @Test
    void keepsHyphenatedWordsAndRecognizesLatinLetters() {
        assertEquals(String.join(System.lineSeparator(), " byte", " Java-код java"),
                group("Java-код\tjava + byte = 2"));
    }

    @Test
    void returnsEmptyResultWhenThereAreNoWords() {
        assertEquals("", group(""));
        assertEquals("", group("  \t\r\n123?! += "));
    }
}
