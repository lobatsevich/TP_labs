package org.example.service;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class DecompressionService {
    private static final Pattern TOKEN = Pattern.compile("([^0-9])([0-9]*)");

    public static String decompressWithString(String text) {
        validate(text);
        StringBuilder result = new StringBuilder();
        Matcher matcher = TOKEN.matcher(text);
        while (matcher.find()) {
            result.append(expand(matcher.group(1), matcher.group(2)));
        }
        return result.toString();
    }

    public static String decompressWithStream(String text) {
        validate(text);
        return TOKEN.matcher(text).results()
                .map(match -> expand(match.group(1), match.group(2)))
                .collect(Collectors.joining());
    }

    private static String expand(String symbol, String countText) {
        if (countText.isEmpty()) {
            return symbol;
        }
        int count;
        try {
            count = Integer.parseInt(countText);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Слишком большое количество повторений", exception);
        }
        if (count < 2 || countText.startsWith("0")) {
            throw new IllegalArgumentException("Количество повторений должно быть не меньше 2 без ведущих нулей");
        }
        return symbol.repeat(count);
    }

    private static void validate(String text) {
        Objects.requireNonNull(text, "Текст не может быть null");
        if (!text.isEmpty() && text.charAt(0) >= '0' && text.charAt(0) <= '9') {
            throw new IllegalArgumentException("Перед количеством повторений должен стоять символ");
        }
    }
}