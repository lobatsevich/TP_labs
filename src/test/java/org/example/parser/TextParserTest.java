package org.example.parser;

import org.example.model.Paragraph;
import org.example.model.PunctuationMark;
import org.example.model.Symbol;
import org.example.model.Word;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextParserTest {
    @Test
    void splitsParagraphsAndKeepsSentencePunctuation() {
        List<Paragraph> paragraphs = TextParser.parse("«Код?!» Да.\r\n\r\nx = 2");

        assertEquals(2, paragraphs.size());
        assertEquals(2, paragraphs.get(0).sentences().size());
        assertEquals(List.of(new PunctuationMark("«"), new Word("Код"),
                        new PunctuationMark("?"), new PunctuationMark("!"), new PunctuationMark("»")),
                paragraphs.get(0).sentences().get(0).lexemes());
        assertEquals(List.of(new Word("Да"), new PunctuationMark(".")),
                paragraphs.get(0).sentences().get(1).lexemes());
        assertEquals(List.of(new Word("x"), new Symbol("="), new Symbol("2")),
                paragraphs.get(1).sentences().get(0).lexemes());
    }
}
