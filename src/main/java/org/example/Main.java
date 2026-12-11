package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.exception.NumberRecordException;
import org.example.service.NumberFileService;
import org.example.service.NumberFileService.Statistics;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.AccessDeniedException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            if (args.length > 1) {
                System.err.println("Укажите один аргумент: путь к входному файлу.");
                System.exit(1);
                return;
            }

            Path input = Path.of(args.length == 0 ? "input.txt" : args[0]);
            Statistics statistics = NumberFileService.read(input);
            LogManager.getLogger(Main.class).info("Прочитано записей: {}", statistics.count());
            System.out.println("Сумма: " + statistics.sum().stripTrailingZeros().toPlainString());
            System.out.println("Среднее: " + statistics.average().stripTrailingZeros().toPlainString());
        } catch (OutOfMemoryError error) {
            System.err.println("Недостаточно памяти для обработки файла.");
            System.exit(1);
        } catch (NumberRecordException exception) {
            fail(exception.getMessage());
        } catch (NoSuchFileException exception) {
            fail("Входной файл не найден: " + exception.getFile());
        } catch (AccessDeniedException exception) {
            fail("Нет доступа к файлу: " + exception.getFile());
        } catch (InvalidPathException exception) {
            fail("Некорректный путь к входному файлу: " + exception.getInput());
        } catch (CharacterCodingException exception) {
            fail("Входной файл должен быть в кодировке UTF-8.");
        } catch (IOException exception) {
            fail("Не удалось прочитать файл: " + exception.getMessage());
        }
    }

    private static void fail(String message) {
        Logger logger = LogManager.getLogger(Main.class);
        logger.error("{}", message);
        System.exit(1);
    }
}
