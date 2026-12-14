package org.cyberclub;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.cyberclub.database.Database;
import org.cyberclub.database.DatabaseException;
import org.cyberclub.domain.Booking;
import org.cyberclub.domain.BookingStatus;
import org.cyberclub.domain.Computer;
import org.cyberclub.domain.ComputerStatus;
import org.cyberclub.domain.ComputerZone;
import org.cyberclub.repository.jdbc.JdbcBookingRepository;
import org.cyberclub.repository.jdbc.JdbcComputerRepository;
import org.cyberclub.repository.jdbc.JdbcCustomerRepository;
import org.cyberclub.service.BookingService;
import org.cyberclub.service.ComputerService;
import org.cyberclub.service.CustomerService;

public final class PostgresChecks {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2030-01-01T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);

    private PostgresChecks() { }

    public static void run() throws SQLException {
        String url = System.getenv("CYBERCLUB_TEST_DB_URL");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Укажите CYBERCLUB_TEST_DB_URL для интеграционных тестов");
        }
        String user = System.getenv().getOrDefault("CYBERCLUB_DB_USER", "cyberclub");
        String password = System.getenv("CYBERCLUB_DB_PASSWORD");
        if (password == null) {
            throw new IllegalStateException("Укажите CYBERCLUB_DB_PASSWORD");
        }
        String schema = "cyberclub_test_" + UUID.randomUUID().toString().replace("-", "");
        Database admin = new Database(url, user, password);
        try (Connection connection = admin.open(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA " + schema);
        }
        try {
            verify(new Database(url, user, password, schema));
        } finally {
            try (Connection connection = admin.open(); Statement statement = connection.createStatement()) {
                statement.execute("DROP SCHEMA " + schema + " CASCADE");
            }
        }
    }

    private static void verify(Database db) throws SQLException {
        db.initialize();
        var computers = new JdbcComputerRepository(db);
        var customers = new JdbcCustomerRepository(db);
        var bookings = new JdbcBookingRepository(db);
        var pc = new ComputerService(computers, bookings, CLOCK);
        var customer = new CustomerService(customers, bookings);
        var service = new BookingService(bookings, computers, customers, CLOCK);

        var computer = pc.add("PC-01", ComputerZone.VIP, new BigDecimal("250.00"));
        var person = customer.add("O'Connor", "+7 900 000 00 01", "test@example.com");
        var booking = service.create(computer.id(), person.id(), NOW, NOW.plusMinutes(90));
        equal(new BigDecimal("375.00"), booking.totalPrice());
        equal(computer, computers.findById(computer.id()).orElseThrow());
        equal(person, customers.findById(person.id()).orElseThrow());
        equal(booking, bookings.findById(booking.id()).orElseThrow());

        db.initialize();
        equal(computer, new JdbcComputerRepository(db).findAll().getFirst());
        equal(person, new JdbcCustomerRepository(db).findAll().getFirst());
        equal(booking, new JdbcBookingRepository(db).findAll().getFirst());

        equal(BookingStatus.ACTIVE, service.start(booking.id()).status());
        equal(BookingStatus.COMPLETED, service.finish(booking.id()).status());
        equal(BookingStatus.COMPLETED, new JdbcBookingRepository(db).findById(booking.id()).orElseThrow().status());
        pc.setStatus(computer.id(), ComputerStatus.MAINTENANCE);
        equal(ComputerStatus.MAINTENANCE, new JdbcComputerRepository(db).findById(computer.id()).orElseThrow().status());
        pc.setStatus(computer.id(), ComputerStatus.AVAILABLE);

        var spare = pc.add("PC-02", ComputerZone.STANDARD, new BigDecimal("150"));
        pc.delete(spare.id());
        equal(false, computers.findById(spare.id()).isPresent());
        if (pc.add("PC-03", ComputerZone.STANDARD, new BigDecimal("150")).id() <= spare.id()) {
            throw new AssertionError("Sequence did not advance");
        }
        var spareCustomer = customer.add("Temporary", "1234567", "temp@example.com");
        customer.delete(spareCustomer.id());
        equal(false, customers.findById(spareCustomer.id()).isPresent());

        var next = service.create(computer.id(), person.id(), NOW.plusHours(2), NOW.plusHours(4));
        expect(IllegalStateException.class, () -> service.create(computer.id(), person.id(), NOW.plusHours(3), NOW.plusHours(5)));
        equal(BookingStatus.CANCELLED, service.cancel(next.id()).status());
        service.create(computer.id(), person.id(), NOW.plusHours(3), NOW.plusHours(5));
        expect(IllegalStateException.class, () -> pc.delete(computer.id()));

        expect(DatabaseException.class, () -> computers.save(new Computer(computers.nextId(), "pc-01",
                ComputerZone.VIP, BigDecimal.TEN, ComputerStatus.AVAILABLE)));
        expect(DatabaseException.class, () -> bookings.save(new Booking(bookings.nextId(), computer.id(), 999999,
                NOW, NOW.plusHours(1), BigDecimal.TEN, BookingStatus.RESERVED)));
        expect(DatabaseException.class, () -> computers.deleteById(computer.id()));
        expect(DatabaseException.class, () -> customers.deleteById(person.id()));
        try (Connection connection = db.open(); Statement statement = connection.createStatement()) {
            try {
                statement.executeUpdate("UPDATE computers SET hourly_rate = -1");
                throw new AssertionError("Negative tariff accepted");
            } catch (SQLException e) {
                equal("23514", e.getSQLState());
            }
        }
        System.out.println("PASS: 6 PostgreSQL integration scenario groups");
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e)) {
                return;
            }
            throw new AssertionError("Unexpected exception", e);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }

    public static void main(String[] args) throws SQLException {
        run();
    }
}
