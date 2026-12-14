package org.cyberclub;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Scanner;
import org.cyberclub.cli.ConsoleApplication;
import org.cyberclub.domain.BookingStatus;
import org.cyberclub.domain.ComputerStatus;
import org.cyberclub.domain.ComputerZone;
import org.cyberclub.repository.inmemory.InMemoryBookingRepository;
import org.cyberclub.repository.inmemory.InMemoryComputerRepository;
import org.cyberclub.repository.inmemory.InMemoryCustomerRepository;
import org.cyberclub.service.BookingService;
import org.cyberclub.service.ComputerService;
import org.cyberclub.service.CustomerService;

public final class ProjectChecks {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2030-01-01T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);
    private static final BigDecimal RATE = new BigDecimal("250.00");

    private static final class Fixture {
        final InMemoryComputerRepository computers = new InMemoryComputerRepository();
        final InMemoryCustomerRepository customers = new InMemoryCustomerRepository();
        final InMemoryBookingRepository bookings = new InMemoryBookingRepository();
        final ComputerService pc = new ComputerService(computers, bookings, CLOCK);
        final CustomerService customer = new CustomerService(customers, bookings);
        final BookingService booking = new BookingService(bookings, computers, customers, CLOCK);

        Fixture() {
            pc.add("PC-01", ComputerZone.VIP, RATE);
            customer.add("Test User", "+7 900 000 00 01", "test@example.com");
        }
    }

    private ProjectChecks() { }

    static void repository() {
        Fixture f = new Fixture();
        var second = f.pc.add("PC-02", ComputerZone.STANDARD, RATE);
        equal(2L, second.id());
        equal(second, f.pc.find(second.id()));
        f.pc.delete(second.id());
        equal(1, f.pc.list().size());
        equal(3L, f.pc.add("PC-03", ComputerZone.STANDARD, RATE).id());
        fails(UnsupportedOperationException.class, () -> f.pc.list().clear());
        equal(0, new InMemoryComputerRepository().findAll().size());
    }

    static void invalidComputer() {
        Fixture f = new Fixture();
        fails(IllegalArgumentException.class, () -> f.pc.add(" ", ComputerZone.VIP, RATE));
        fails(IllegalArgumentException.class, () -> f.pc.add("PC-02", ComputerZone.VIP, BigDecimal.ZERO));
        fails(IllegalArgumentException.class, () -> f.pc.add("PC-02", ComputerZone.VIP, new BigDecimal("1.001")));
        fails(IllegalArgumentException.class, () -> f.pc.add("pc-01", ComputerZone.VIP, RATE));
        equal(1, f.pc.list().size());
    }

    static void invalidCustomer() {
        Fixture f = new Fixture();
        fails(IllegalArgumentException.class, () -> f.customer.add("", "1234567", "x@example.com"));
        fails(IllegalArgumentException.class, () -> f.customer.add("Test", "abc", "x@example.com"));
        fails(IllegalArgumentException.class, () -> f.customer.add("Test", "1234567", "bad-email"));
        fails(IllegalArgumentException.class, () -> f.customer.add("Test", "1234567", "TEST@example.com"));
        equal(1, f.customer.list().size());
    }

    static void price() {
        Fixture f = new Fixture();
        equal(new BigDecimal("375.00"), f.booking.create(1, 1, NOW, NOW.plusMinutes(90)).totalPrice());
        equal(new BigDecimal("4.17"), f.booking.create(1, 1, NOW.plusHours(2), NOW.plusHours(2).plusMinutes(1)).totalPrice());
    }

    static void overlap() {
        Fixture f = new Fixture();
        f.booking.create(1, 1, NOW.plusHours(1), NOW.plusHours(3));
        fails(IllegalStateException.class, () -> f.booking.create(1, 1, NOW.plusHours(2), NOW.plusHours(4)));
        fails(IllegalStateException.class, () -> f.booking.create(1, 1, NOW, NOW.plusHours(4)));
        f.booking.create(1, 1, NOW, NOW.plusHours(1));
        f.booking.create(1, 1, NOW.plusHours(3), NOW.plusHours(4));
        f.pc.add("PC-02", ComputerZone.STANDARD, RATE);
        f.booking.create(2, 1, NOW.plusHours(2), NOW.plusHours(4));
        equal(4, f.booking.list().size());
    }

    static void invalidPeriod() {
        Fixture f = new Fixture();
        fails(IllegalArgumentException.class, () -> f.booking.create(1, 1, NOW, NOW));
        fails(IllegalArgumentException.class, () -> f.booking.create(1, 1, NOW.plusHours(1), NOW));
        fails(IllegalArgumentException.class, () -> f.booking.create(1, 1, NOW.minusMinutes(1), NOW.plusHours(1)));
        fails(IllegalArgumentException.class, () -> f.booking.create(1, 1, NOW.plusSeconds(1), NOW.plusHours(1)));
    }

    static void unknownReferences() {
        Fixture f = new Fixture();
        fails(IllegalArgumentException.class, () -> f.booking.create(999, 1, NOW, NOW.plusHours(1)));
        fails(IllegalArgumentException.class, () -> f.booking.create(1, 999, NOW, NOW.plusHours(1)));
        equal(0, f.booking.list().size());
    }

    static void maintenance() {
        Fixture f = new Fixture();
        f.pc.setStatus(1, ComputerStatus.MAINTENANCE);
        fails(IllegalStateException.class, () -> f.booking.create(1, 1, NOW, NOW.plusHours(1)));
        f.pc.setStatus(1, ComputerStatus.AVAILABLE);
        f.booking.create(1, 1, NOW.plusHours(1), NOW.plusHours(2));
        fails(IllegalStateException.class, () -> f.pc.setStatus(1, ComputerStatus.MAINTENANCE));
    }

    static void lifecycle() {
        Fixture f = new Fixture();
        var booking = f.booking.create(1, 1, NOW, NOW.plusHours(1));
        equal(BookingStatus.RESERVED, booking.status());
        fails(IllegalStateException.class, () -> f.booking.finish(booking.id()));
        equal(BookingStatus.ACTIVE, f.booking.start(booking.id()).status());
        fails(IllegalStateException.class, () -> f.booking.cancel(booking.id()));
        equal(BookingStatus.COMPLETED, f.booking.finish(booking.id()).status());
        fails(IllegalStateException.class, () -> f.booking.start(booking.id()));
    }

    static void startWindow() {
        Fixture f = new Fixture();
        var booking = f.booking.create(1, 1, NOW.plusHours(1), NOW.plusHours(2));
        fails(IllegalStateException.class, () -> f.booking.start(booking.id()));
        var later = new BookingService(f.bookings, f.computers, f.customers,
                Clock.offset(CLOCK, java.time.Duration.ofHours(2)));
        fails(IllegalStateException.class, () -> later.start(booking.id()));
    }

    static void activeOverrun() {
        Fixture f = new Fixture();
        var first = f.booking.create(1, 1, NOW, NOW.plusHours(1));
        var second = f.booking.create(1, 1, NOW.plusHours(1), NOW.plusHours(2));
        f.booking.start(first.id());
        var later = new BookingService(f.bookings, f.computers, f.customers,
                Clock.offset(CLOCK, java.time.Duration.ofHours(1)));
        fails(IllegalStateException.class, () -> later.start(second.id()));
        later.finish(first.id());
        equal(BookingStatus.ACTIVE, later.start(second.id()).status());
    }

    static void cancellation() {
        Fixture f = new Fixture();
        var booking = f.booking.create(1, 1, NOW, NOW.plusHours(1));
        equal(BookingStatus.CANCELLED, f.booking.cancel(booking.id()).status());
        fails(IllegalStateException.class, () -> f.booking.cancel(booking.id()));
        equal(BookingStatus.RESERVED, f.booking.create(1, 1, NOW, NOW.plusHours(1)).status());
    }

    static void deletion() {
        Fixture f = new Fixture();
        var booking = f.booking.create(1, 1, NOW, NOW.plusHours(1));
        fails(IllegalStateException.class, () -> f.pc.delete(1));
        fails(IllegalStateException.class, () -> f.customer.delete(1));
        f.booking.cancel(booking.id());
        fails(IllegalStateException.class, () -> f.pc.delete(1));
        fails(IllegalStateException.class, () -> f.customer.delete(1));
    }

    static void cli() {
        Fixture f = new Fixture();
        String input = "HELP\nunknown\ncomputer find\nabc\ncomputer list\nbooking create\n1\n1\n2030-02-30 10:00\n"
                + "booking create\n1\n1\n2030-01-01 10:00\n2030-01-01 11:30\nbooking list\nexit\n";
        StringWriter writer = new StringWriter();
        try (Scanner scanner = new Scanner(input)) {
            new ConsoleApplication(scanner, new PrintWriter(writer, true), f.pc, f.customer, f.booking).run();
        }
        String output = writer.toString();
        for (String expected : new String[]{"booking create", "Неизвестная команда", "ID должен быть целым числом",
                "PC-01", "существующую дату", "Бронирование создано", "375.00", "До свидания"}) {
            if (!output.contains(expected)) {
                throw new AssertionError("CLI output missing: " + expected);
            }
        }
        equal(1, f.booking.list().size());
    }

    static void eof() {
        Fixture f = new Fixture();
        StringWriter writer = new StringWriter();
        try (Scanner scanner = new Scanner("computer add\n")) {
            new ConsoleApplication(scanner, new PrintWriter(writer, true), f.pc, f.customer, f.booking).run();
        }
        equal(1, f.pc.list().size());
        if (!writer.toString().contains("До свидания")) {
            throw new AssertionError("CLI failed to handle EOF");
        }
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static void fails(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (expected.isInstance(e)) {
                return;
            }
            throw new AssertionError("Wrong exception: " + e, e);
        }
        throw new AssertionError("Expected exception: " + expected.getSimpleName());
    }

    public static void main(String[] args) {
        Runnable[] checks = {ProjectChecks::repository, ProjectChecks::invalidComputer, ProjectChecks::invalidCustomer,
                ProjectChecks::price, ProjectChecks::overlap, ProjectChecks::invalidPeriod, ProjectChecks::unknownReferences,
                ProjectChecks::maintenance, ProjectChecks::lifecycle, ProjectChecks::startWindow, ProjectChecks::activeOverrun,
                ProjectChecks::cancellation, ProjectChecks::deletion, ProjectChecks::cli, ProjectChecks::eof};
        for (Runnable check : checks) {
            check.run();
        }
        System.out.println("PASS: " + checks.length + "/" + checks.length + " scenarios");
    }
}
