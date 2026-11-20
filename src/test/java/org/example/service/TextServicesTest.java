package org.example.service;

import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class TextServicesTest {
    private String transform(boolean stream, String text, char symbol, int flag, int k) {
        return stream ? CharacterService.transformWithStream(text, symbol, flag, k)
                : CharacterService.transformWithString(text, symbol, flag, k);
    }
    private Set<Character> find(boolean stream, String text) {
        return stream ? ConsonantService.findWithStream(text) : ConsonantService.findWithString(text);
    }
    private String decompress(boolean stream, String text) {
        return stream ? DecompressionService.decompressWithStream(text)
                : DecompressionService.decompressWithString(text);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void removesAllLiteralSymbols(boolean stream) {
        assertEquals("аб\r\nв\n", transform(stream, "а*б*\r\n*в\n", '*', 0, 1));
        assertEquals("ab", transform(stream, "$a$b$", '$', 0, 1));
        assertEquals("", transform(stream, "aaa", 'a', 0, 1));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void insertsPerLinePreservingSeparators(boolean stream) {
        assertEquals("ab*cd\r\nxy*\nq\n\n", transform(stream, "abcd\r\nxy\nq\n\n", '*', 1, 2));
        assertEquals("a!b\rc!d\u2028e!f", transform(stream, "ab\rcd\u2028ef", '!', 1, 1));
        assertEquals("", transform(stream, "", '*', 1, 1));
        assertEquals("a", transform(stream, "a", '*', 1, Integer.MAX_VALUE));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void validatesTransformation(boolean stream) {
        assertThrows(NullPointerException.class, () -> transform(stream, null, '*', 0, 1));
        assertThrows(IllegalArgumentException.class, () -> transform(stream, "abc", '*', 2, 1));
        assertThrows(IllegalArgumentException.class, () -> transform(stream, "abc", '*', 1, 0));
        assertThrows(IllegalArgumentException.class, () -> transform(stream, "abc", '*', 1, -1));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void countsWordsRatherThanLetterOccurrences(boolean stream) {
        assertEquals(Set.of('б', 'в'), find(stream, "Ббб боб Вова"));
        assertEquals(Set.of('л', 'р'), find(stream, "Мама мыла раму. Рама мала."));
        assertEquals(Set.of(), find(stream, "КОТ кот Кот"));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void recognizesConsonantsAndWordBoundaries(boolean stream) {
        assertEquals(Set.of('й', 'ц'), find(stream, "Йой цац"));
        assertEquals(Set.of('b', 'c', 'd'), find(stream, "BBB, b! Cc; d"));
        assertEquals(Set.of(), find(stream, "АЕЁИОУЫЭЮЯ ьъ aeiou 123 !!!"));
        assertEquals(Set.of(), find(stream, ""));
        assertThrows(NullPointerException.class, () -> find(stream, null));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void decompressesExampleAndMultidigitCounts(boolean stream) {
        assertEquals("hellowoooorld", decompress(stream, "hel2owo4rld"));
        assertEquals("aaabbbbcc", decompress(stream, "a3b4c2"));
        assertEquals("a".repeat(12) + "B".repeat(20), decompress(stream, "a12B20"));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void preservesUncompressedTextAndExpandsWhitespace(boolean stream) {
        assertEquals("Hello, world!\n", decompress(stream, "Hello, world!\n"));
        assertEquals("  !!!\n\n", decompress(stream, " 2!3\n2"));
        assertEquals("", decompress(stream, ""));
    }
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rejectsMalformedEncoding(boolean stream) {
        for (String invalid : new String[]{"2a", "123", "a0", "a1", "a02", "a999999999999"}) {
            assertThrows(IllegalArgumentException.class, () -> decompress(stream, invalid), invalid);
        }
        assertThrows(NullPointerException.class, () -> decompress(stream, null));
    }
}