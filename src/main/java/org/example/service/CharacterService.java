package org.example.service;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class CharacterService {
    private static final Pattern LINE = Pattern.compile(
            "([^\\r\\n\\x0B\\f\\u0085\\u2028\\u2029]*)(\\R|$)");

    public static String transformWithString(String text, char symbol, int flag, int k) {
        validate(text, flag, k);
        StringBuilder result = new StringBuilder();
        Matcher matcher = LINE.matcher(text);
        while (matcher.find()) {
            result.append(transformLine(matcher.group(1), symbol, flag, k));
            result.append(matcher.group(2));
        }
        return result.toString();
    }

    public static String transformWithStream(String text, char symbol, int flag, int k) {
        validate(text, flag, k);
        return LINE.matcher(text).results()
                .map(match -> transformLine(match.group(1), symbol, flag, k) + match.group(2))
                .collect(Collectors.joining());
    }

    private static String transformLine(String line, char symbol, int flag, int k) {
        if (flag == 0) {
            return line.replace(String.valueOf(symbol), "");
        }
        if (k > line.length()) {
            return line;
        }
        return line.substring(0, k) + symbol + line.substring(k);
    }

    private static void validate(String text, int flag, int k) {
        Objects.requireNonNull(text, "Текст не может быть null");
        if (flag != 0 && flag != 1) {
            throw new IllegalArgumentException("Признак должен быть 0 или 1");
        }
        if (flag == 1 && k < 1) {
            throw new IllegalArgumentException("Номер символа должен быть положительным");
        }
    }
}