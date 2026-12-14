package org.cyberclub.validation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

public final class Validation {
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9 ()-]{7,25}");
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    private Validation() { }

    public static <T> T required(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + ": значение обязательно");
        }
        return value;
    }

    public static String text(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + ": поле не должно быть пустым");
        }
        return value.strip();
    }

    public static long id(long value) {
        if (value <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным");
        }
        return value;
    }

    public static BigDecimal money(BigDecimal value, boolean allowZero) {
        required(value, "Сумма");
        if (value.signum() < 0 || (!allowZero && value.signum() == 0)) {
            throw new IllegalArgumentException("Некорректная денежная сумма");
        }
        try {
            return value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Допускается не более двух знаков после запятой");
        }
    }

    public static String phone(String value) {
        String phone = text(value, "Телефон");
        long digits = phone.chars().filter(Character::isDigit).count();
        if (!PHONE.matcher(phone).matches() || digits < 7 || digits > 15) {
            throw new IllegalArgumentException("Некорректный номер телефона");
        }
        return phone;
    }

    public static String email(String value) {
        String email = text(value, "Email");
        if (!EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Некорректный email");
        }
        return email;
    }
}
