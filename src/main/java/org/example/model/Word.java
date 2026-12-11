package org.example.model;

import java.text.Normalizer;

public record Word(String text) implements Lexeme {
    public String firstLetter() {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);
        return Character.toString(normalized.codePointAt(0));
    }
}
