package org.cyberclub.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.cyberclub.database.Database;
import org.cyberclub.database.DatabaseException;
import org.cyberclub.domain.Identifiable;
import org.cyberclub.repository.Repository;

public abstract class JdbcRepository<T extends Identifiable> implements Repository<T> {
    private final Database database;
    private final String table;
    private final String columns;
    private final String upsert;

    protected JdbcRepository(Database database, String table, String columns, String upsert) {
        this.database = Objects.requireNonNull(database);
        this.table = table;
        this.columns = columns;
        this.upsert = upsert;
    }

    protected abstract void bind(PreparedStatement statement, T entity) throws SQLException;
    protected abstract T map(ResultSet row) throws SQLException;

    @Override
    public long nextId() {
        String sql = "SELECT nextval(pg_get_serial_sequence(?, 'id')::regclass)";
        try (Connection connection = database.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, table);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    throw new IllegalStateException("Не удалось получить ID");
                }
                return row.getLong(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Получение ID", e);
        }
    }

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity);
        try (Connection connection = database.open(); PreparedStatement statement = connection.prepareStatement(upsert)) {
            bind(statement, entity);
            statement.executeUpdate();
            return entity;
        } catch (SQLException e) {
            throw new DatabaseException("Сохранение " + table, e);
        }
    }

    @Override
    public Optional<T> findById(long id) {
        String sql = "SELECT " + columns + " FROM " + table + " WHERE id = ?";
        try (Connection connection = database.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(map(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Поиск " + table, e);
        }
    }

    @Override
    public List<T> findAll() {
        String sql = "SELECT " + columns + " FROM " + table + " ORDER BY id";
        try (Connection connection = database.open(); PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) {
                result.add(map(rows));
            }
            return List.copyOf(result);
        } catch (SQLException e) {
            throw new DatabaseException("Чтение " + table, e);
        }
    }

    @Override
    public boolean deleteById(long id) {
        String sql = "DELETE FROM " + table + " WHERE id = ?";
        try (Connection connection = database.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Удаление " + table, e);
        }
    }
}
