package org.cyberclub.database;

import java.sql.SQLException;

public final class DatabaseException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public DatabaseException(String operation, SQLException cause) {
        super(operation + ": " + describe(cause), cause);
    }

    private static String describe(SQLException cause) {
        String state = cause.getSQLState();
        if (cause.getMessage() != null && cause.getMessage().startsWith("No suitable driver")) {
            return "JDBC-драйвер PostgreSQL не найден; соберите проект через Maven";
        }
        if (state == null) {
            return "ошибка JDBC; проверьте настройки подключения и наличие драйвера";
        }
        return switch (state) {
            case "23505" -> "нарушена уникальность данных";
            case "23503" -> "нарушена ссылочная целостность";
            case "23514", "23502" -> "данные не соответствуют ограничениям таблицы";
            case "28P01", "28000" -> "ошибка авторизации PostgreSQL";
            case "3D000" -> "база данных не существует";
            case "42501" -> "недостаточно прав PostgreSQL";
            default -> state.startsWith("08") ? "нет подключения к PostgreSQL (SQLState " + state + ")"
                    : "ошибка PostgreSQL (SQLState " + state + ")";
        };
    }
}
