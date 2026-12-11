package org.example.model;

public sealed interface Lexeme permits Word, PunctuationMark, Symbol {
    String text();
}
