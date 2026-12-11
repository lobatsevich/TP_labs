package org.example.service;

import org.example.model.Lexeme;
import org.example.model.Paragraph;
import org.example.model.Sentence;
import org.example.model.Word;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

public final class WordGroupingService {
    public static String groupByFirstLetter(List<Paragraph> paragraphs) {
        Collator alphabet = Collator.getInstance(Locale.forLanguageTag("ru"));
        alphabet.setStrength(Collator.SECONDARY);
        Map<String, List<String>> groups = new TreeMap<>(alphabet);
        for (Paragraph paragraph : paragraphs) {
            for (Sentence sentence : paragraph.sentences()) {
                for (Lexeme lexeme : sentence.lexemes()) {
                    if (lexeme instanceof Word word) {
                        groups.computeIfAbsent(word.firstLetter(), key -> new ArrayList<>())
                                .add(word.text());
                    }
                }
            }
        }

        StringJoiner lines = new StringJoiner(System.lineSeparator());
        for (List<String> words : groups.values()) {
            lines.add(" " + String.join(" ", words));
        }
        return lines.toString();
    }
}
