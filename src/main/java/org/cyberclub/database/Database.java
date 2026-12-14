package org.cyberclub.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.Properties;

public final class Database {
    private final String url;
    private final String user;
    private final String password;
    private final String schema;

    public Database(String url, String user, String password) {
        this(url, user, password, "public");
    }

    public Database(String url, String user, String password, String schema) {
        this.url = Objects.requireNonNull(url);
        this.user = Objects.requireNonNull(user);
        this.password = Objects.requireNonNull(password);
        if (!url.startsWith("jdbc:postgresql:")) {
            throw new IllegalArgumentException("Ожидается JDBC URL PostgreSQL");
        }
        if (!schema.matches("[a-z][a-z0-9_]*")) {
            throw new IllegalArgumentException("Некорректное имя схемы");
        }
        this.schema = schema;
    }

    public static Database fromEnvironment() {
        String password = System.getenv("CYBERCLUB_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Укажите переменную CYBERCLUB_DB_PASSWORD");
        }
        return new Database(System.getenv().getOrDefault("CYBERCLUB_DB_URL", "jdbc:postgresql://localhost:5432/cyberclub"),
                System.getenv().getOrDefault("CYBERCLUB_DB_USER", "cyberclub"), password);
    }

    public Connection open() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("connectTimeout", "5");
        Connection connection = DriverManager.getConnection(url, properties);
        try {
            connection.setSchema(schema);
            return connection;
        } catch (SQLException e) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    public void initialize() {
        String sql;
        try (InputStream stream = Database.class.getResourceAsStream("/db/schema.sql")) {
            if (stream == null) {
                throw new IllegalStateException("Ресурс db/schema.sql не найден");
            }
            sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать SQL-схему", e);
        }
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                for (String command : sql.split(";")) {
                    if (!command.isBlank()) {
                        statement.execute(command);
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Инициализация базы данных", e);
        }
    }
}
