package org.example.service;

import org.example.exception.NumberRecordException;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Arrays;
import java.util.IllformedLocaleException;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class NumberFileService {
    private static final BigDecimal MAX_NUMBER = new BigDecimal(Double.MAX_VALUE);
    private static final Set<Locale> NUMBER_LOCALES = Arrays.stream(NumberFormat.getAvailableLocales())
            .collect(Collectors.toUnmodifiableSet());

    private NumberFileService() {
    }

    public static Statistics read(Path path) throws IOException, NumberRecordException {
        BigDecimal sum = BigDecimal.ZERO;
        long count = 0;
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (count == 0 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                count++;
                sum = sum.add(parseRecord(line, count));
            }
        }
        if (count == 0) {
            throw new NumberRecordException(0, "Файл не содержит записей.");
        }
        return new Statistics(count, sum, sum.divide(BigDecimal.valueOf(count), MathContext.DECIMAL128));
    }

    private static BigDecimal parseRecord(String line, long lineNumber) throws NumberRecordException {
        int separator = line.indexOf(';');
        if (separator <= 0 || separator != line.lastIndexOf(';')) {
            throw new NumberRecordException(lineNumber, "Ожидается запись в формате «локаль;число».");
        }

        String localeTag = line.substring(0, separator).strip();
        String value = line.substring(separator + 1).strip();
        if (localeTag.isEmpty() || value.isEmpty()) {
            throw new NumberRecordException(lineNumber, "Укажите локаль и число.");
        }

        Locale locale;
        try {
            locale = new Locale.Builder().setLanguageTag(localeTag).build();
        } catch (IllformedLocaleException exception) {
            throw new NumberRecordException(lineNumber, "Некорректная локаль «" + localeTag + "».");
        }
        if (locale.getLanguage().isEmpty() || !NUMBER_LOCALES.contains(locale.stripExtensions())) {
            throw new NumberRecordException(lineNumber, "Локаль «" + localeTag + "» не поддерживается.");
        }

        DecimalFormat format = (DecimalFormat) NumberFormat.getNumberInstance(locale);
        format.setParseBigDecimal(true);
        if (value.startsWith("+") && value.length() > 1
                && (Character.isDigit(value.charAt(1))
                || value.charAt(1) == format.getDecimalFormatSymbols().getDecimalSeparator())) {
            value = value.substring(1);
        }
        ParsePosition position = new ParsePosition(0);
        Number parsed = format.parse(value, position);
        if (parsed == null || position.getIndex() != value.length() || !hasValidGrouping(value, format)) {
            throw new NumberRecordException(lineNumber, "Некорректное число для локали «" + localeTag + "».");
        }
        if (parsed instanceof Double special && special.isNaN()) {
            throw new NumberRecordException(lineNumber, "Ожидается конечное число.");
        }
        if (!(parsed instanceof BigDecimal number) || number.abs().compareTo(MAX_NUMBER) > 0
                || (number.signum() != 0 && number.doubleValue() == 0)) {
            throw new NumberRecordException(lineNumber, "Число выходит за допустимый диапазон double.");
        }
        return number.signum() == 0 ? BigDecimal.ZERO : number;
    }

    private static boolean hasValidGrouping(String value, DecimalFormat format) {
        DecimalFormatSymbols symbols = format.getDecimalFormatSymbols();
        char separator = symbols.getGroupingSeparator();
        int groupStart = value.indexOf(separator);
        if (groupStart < 0) {
            return true;
        }

        int firstDigit = groupStart;
        while (firstDigit > 0 && Character.isDigit(value.charAt(firstDigit - 1))) {
            firstDigit--;
        }
        int groupSize = format.getGroupingSize();
        if (groupStart == firstDigit || groupStart - firstDigit > groupSize) {
            return false;
        }

        while (groupStart < value.length() && value.charAt(groupStart) == separator) {
            int next = groupStart + 1;
            while (next < value.length() && Character.isDigit(value.charAt(next))) {
                next++;
            }
            if (next - groupStart - 1 != groupSize) {
                return false;
            }
            groupStart = next;
        }
        return value.indexOf(separator, groupStart) < 0;
    }

    public record Statistics(long count, BigDecimal sum, BigDecimal average) {
    }
}
