package org.cyberclub.cli;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class ConsoleInput {
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private final Scanner scanner;
    private final PrintWriter output;

    public ConsoleInput(Scanner scanner, PrintWriter output) {
        this.scanner = scanner;
        this.output = output;
    }

    public String read(String prompt) {
        output.print(prompt);
        output.flush();
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Конец ввода");
        }
        return scanner.nextLine().strip();
    }

    public long id(String prompt) {
        try {
            return Long.parseLong(read(prompt));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID должен быть целым числом");
        }
    }

    public BigDecimal money(String prompt) {
        try {
            return new BigDecimal(read(prompt).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Введите денежную сумму числом");
        }
    }

    public LocalDateTime dateTime(String prompt) {
        return LocalDateTime.parse(read(prompt + " (гггг-мм-дд чч:мм): "), DATE_TIME);
    }

    public <E extends Enum<E>> E choice(String prompt, Class<E> type) {
        String value = read(prompt).toUpperCase(Locale.ROOT);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный вариант: " + value);
        }
    }
}
