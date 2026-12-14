package org.cyberclub.repository.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import org.cyberclub.database.Database;
import org.cyberclub.domain.Booking;
import org.cyberclub.domain.BookingStatus;
import org.cyberclub.repository.BookingRepository;

public final class JdbcBookingRepository extends JdbcRepository<Booking> implements BookingRepository {
    public JdbcBookingRepository(Database database) {
        super(database, "bookings", "id, computer_id, customer_id, start_time, end_time, total_price, status", """
                INSERT INTO bookings (id, computer_id, customer_id, start_time, end_time, total_price, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET computer_id = EXCLUDED.computer_id, customer_id = EXCLUDED.customer_id,
                start_time = EXCLUDED.start_time, end_time = EXCLUDED.end_time,
                total_price = EXCLUDED.total_price, status = EXCLUDED.status
                """);
    }

    @Override
    protected void bind(PreparedStatement statement, Booking entity) throws SQLException {
        statement.setLong(1, entity.id());
        statement.setLong(2, entity.computerId());
        statement.setLong(3, entity.customerId());
        statement.setObject(4, entity.startTime());
        statement.setObject(5, entity.endTime());
        statement.setBigDecimal(6, entity.totalPrice());
        statement.setString(7, entity.status().name());
    }

    @Override
    protected Booking map(ResultSet row) throws SQLException {
        return new Booking(row.getLong("id"), row.getLong("computer_id"), row.getLong("customer_id"),
                row.getObject("start_time", LocalDateTime.class), row.getObject("end_time", LocalDateTime.class),
                row.getBigDecimal("total_price"), BookingStatus.valueOf(row.getString("status")));
    }
}
