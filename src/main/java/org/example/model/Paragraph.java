package org.example.model;

import java.util.List;

public record Paragraph(List<Sentence> sentences) {
    public Paragraph {
        sentences = List.copyOf(sentences);
    }
}
