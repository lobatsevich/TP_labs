package org.example.parser;

import org.example.model.Lexeme;
import org.example.model.Paragraph;
import org.example.model.PunctuationMark;
import org.example.model.Sentence;
import org.example.model.Symbol;
import org.example.model.Word;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextParser {
    private static final Pattern SENTENCE = Pattern.compile("[^.!?…]*[.!?…]+[»”’\")\\]]*|[^.!?…]+");
    private static final String LETTERS = "\\p{L}[\\p{L}\\p{M}]*";
    private static final Pattern TOKEN = Pattern.compile(
            "(?<word>" + LETTERS + "(?:[-‐‑]" + LETTERS + ")*)|(?<punct>\\p{P})|\\S",
            Pattern.UNICODE_CHARACTER_CLASS);

    public static List<Paragraph> parse(String text) {
        List<Paragraph> paragraphs = new ArrayList<>();
        for (String line : text.lines().toList()) {
            List<Sentence> sentences = new ArrayList<>();
            Matcher matcher = SENTENCE.matcher(line);
            while (matcher.find()) {
                List<Lexeme> lexemes = parseLexemes(matcher.group());
                if (!lexemes.isEmpty()) {
                    sentences.add(new Sentence(lexemes));
                }
            }
            if (!sentences.isEmpty()) {
                paragraphs.add(new Paragraph(sentences));
            }
        }
        return paragraphs;
    }

    private static List<Lexeme> parseLexemes(String sentence) {
        List<Lexeme> lexemes = new ArrayList<>();
        Matcher tokens = TOKEN.matcher(sentence);
        while (tokens.find()) {
            String value = tokens.group();
            if (tokens.group("word") != null) {
                lexemes.add(new Word(value));
            } else if (tokens.group("punct") != null) {
                lexemes.add(new PunctuationMark(value));
            } else {
                lexemes.add(new Symbol(value));
            }
        }
        return lexemes;
    }
}
