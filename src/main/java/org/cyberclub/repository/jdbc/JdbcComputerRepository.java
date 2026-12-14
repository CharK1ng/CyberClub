package org.cyberclub.repository.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.cyberclub.database.Database;
import org.cyberclub.domain.Computer;
import org.cyberclub.domain.ComputerStatus;
import org.cyberclub.domain.ComputerZone;
import org.cyberclub.repository.ComputerRepository;

public final class JdbcComputerRepository extends JdbcRepository<Computer> implements ComputerRepository {
    public JdbcComputerRepository(Database database) {
        super(database, "computers", "id, name, zone, hourly_rate, status", """
                INSERT INTO computers (id, name, zone, hourly_rate, status) VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, zone = EXCLUDED.zone,
                hourly_rate = EXCLUDED.hourly_rate, status = EXCLUDED.status
                """);
    }

    @Override
    protected void bind(PreparedStatement statement, Computer entity) throws SQLException {
        statement.setLong(1, entity.id());
        statement.setString(2, entity.name());
        statement.setString(3, entity.zone().name());
        statement.setBigDecimal(4, entity.hourlyRate());
        statement.setString(5, entity.status().name());
    }

    @Override
    protected Computer map(ResultSet row) throws SQLException {
        return new Computer(row.getLong("id"), row.getString("name"), ComputerZone.valueOf(row.getString("zone")),
                row.getBigDecimal("hourly_rate"), ComputerStatus.valueOf(row.getString("status")));
    }
}
