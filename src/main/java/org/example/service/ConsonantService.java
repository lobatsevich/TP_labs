package org.example.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class ConsonantService {
    private static final Pattern WORD = Pattern.compile("\\p{L}+");
    private static final String CONSONANTS = "бвгджзйклмнпрстфхцчшщbcdfghjklmnpqrstvwxyz";

    public static Set<Character> findWithString(String text) {
        Objects.requireNonNull(text, "Текст не может быть null");
        Map<Character, Integer> counts = new HashMap<>();
        Matcher words = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (words.find()) {
            Set<Character> seen = new HashSet<>();
            String word = words.group();
            for (int i = 0; i < word.length(); i++) {
                char letter = word.charAt(i);
                if (CONSONANTS.indexOf(letter) >= 0 && seen.add(letter)) {
                    counts.merge(letter, 1, Integer::sum);
                }
            }
        }
        Set<Character> result = new TreeSet<>();
        for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
            if (entry.getValue() <= 2) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    public static Set<Character> findWithStream(String text) {
        Objects.requireNonNull(text, "Текст не может быть null");
        return WORD.matcher(text.toLowerCase(Locale.ROOT)).results()
                .flatMap(word -> word.group().chars()
                        .filter(letter -> CONSONANTS.indexOf(letter) >= 0)
                        .distinct()
                        .mapToObj(letter -> (char) letter))
                .collect(Collectors.groupingBy(letter -> letter, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() <= 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(TreeSet::new));
    }
}