package org.example.service;

import org.example.exception.NumberRecordException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NumberFileServiceTest {
    @TempDir
    Path directory;

    @Test
    void readsLocalizedNumbersAndComputesStatistics() throws IOException, NumberRecordException {
        Path input = write("\uFEFFen-US;1,234.50\r\n"
                + "de-DE;-1.234,25\r\nfr-FR;+0,50\r\nru-RU;0,15\r\n");

        NumberFileService.Statistics statistics = NumberFileService.read(input);

        assertEquals(4, statistics.count());
        assertEquals(new BigDecimal("0.90"), statistics.sum());
        assertEquals(new BigDecimal("0.225"), statistics.average());
    }

    @Test
    void rejectsAnEmptyFile() throws IOException {
        Path input = write("");
        NumberRecordException exception = assertThrows(NumberRecordException.class,
                () -> NumberFileService.read(input));
        assertEquals(0, exception.getLineNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "de-DE;", ";1", "wrong_tag;1", "xx-ZZ;1", "en-US;1,23",
            "de-DE;1,2.3", "en-US;3.5abc", "en-US;+-3.5", "en-US;NaN"})
    void rejectsMalformedRecordsWithLineNumber(String record) throws IOException {
        Path input = write("en-US;1\n" + record + "\n");
        NumberRecordException exception = assertThrows(NumberRecordException.class,
                () -> NumberFileService.read(input));
        assertEquals(2, exception.getLineNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1E309", "-1E309", "1E-400", "∞"})
    void rejectsValuesOutsideDoubleRange(String value) throws IOException {
        Path input = write("en-US;" + value);
        NumberRecordException exception = assertThrows(NumberRecordException.class,
                () -> NumberFileService.read(input));
        assertTrue(exception.getMessage().contains("диапазон double"));
    }

    @Test
    void computesSumsLargerThanDoubleCanHold() throws IOException, NumberRecordException {
        Path input = write("en-US;1E308\nen-US;1E308");
        NumberFileService.Statistics statistics = NumberFileService.read(input);
        assertEquals(0, new BigDecimal("2E308").compareTo(statistics.sum()));
        assertEquals(0, new BigDecimal("1E308").compareTo(statistics.average()));
    }

    @Test
    void treatsZeroWithALargeNegativeExponentAsZero() throws IOException, NumberRecordException {
        Path input = write("en-US;1\nen-US;0E-2147483647");
        NumberFileService.Statistics statistics = NumberFileService.read(input);
        assertEquals(BigDecimal.ONE, statistics.sum());
        assertEquals(new BigDecimal("0.5"), statistics.average());
    }

    @Test
    void reportsMissingFile() {
        assertThrows(NoSuchFileException.class,
                () -> NumberFileService.read(directory.resolve("missing.txt")));
    }

    private Path write(String content) throws IOException {
        return Files.writeString(directory.resolve("input.txt"), content);
    }
}
