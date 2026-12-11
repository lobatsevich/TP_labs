package org.example.model;

import java.util.List;

public record Sentence(List<Lexeme> lexemes) {
    public Sentence {
        lexemes = List.copyOf(lexemes);
    }
}
