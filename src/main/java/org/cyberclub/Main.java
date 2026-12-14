package org.cyberclub;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;
import org.cyberclub.cli.ConsoleApplication;
import org.cyberclub.domain.ComputerZone;
import org.cyberclub.database.Database;
import org.cyberclub.repository.jdbc.JdbcBookingRepository;
import org.cyberclub.repository.jdbc.JdbcComputerRepository;
import org.cyberclub.repository.jdbc.JdbcCustomerRepository;
import org.cyberclub.service.BookingService;
import org.cyberclub.service.ComputerService;
import org.cyberclub.service.CustomerService;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        if (args.length > 1 || (args.length == 1 && !args[0].equals("--demo"))) {
            System.err.println("Usage: java -jar cyberclub-2.0.0.jar [--demo]");
            System.exit(2);
            return;
        }
        try {
            run(args);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Ошибка запуска: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(String[] args) {
        Database database = Database.fromEnvironment();
        database.initialize();
        Clock clock = Clock.systemDefaultZone();
        var computerRepository = new JdbcComputerRepository(database);
        var customerRepository = new JdbcCustomerRepository(database);
        var bookingRepository = new JdbcBookingRepository(database);
        var computers = new ComputerService(computerRepository, bookingRepository, clock);
        var customers = new CustomerService(customerRepository, bookingRepository);
        var bookings = new BookingService(bookingRepository, computerRepository, customerRepository, clock);
        if (args.length == 1 && args[0].equals("--demo")) {
            if (computers.list().isEmpty() && customers.list().isEmpty() && bookings.list().isEmpty()) {
                seedDemo(computers, customers, bookings, clock);
            } else {
                System.out.println("Демонстрационные данные не добавлены: база уже содержит записи.");
            }
        }
        var output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new ConsoleApplication(scanner, output, computers, customers, bookings).run();
        }
    }

    private static void seedDemo(ComputerService computers, CustomerService customers,
                                 BookingService bookings, Clock clock) {
        computers.add("PC-01", ComputerZone.STANDARD, new BigDecimal("150"));
        var vip = computers.add("PC-02", ComputerZone.VIP, new BigDecimal("250"));
        computers.add("PC-03", ComputerZone.PREMIUM, new BigDecimal("350"));
        var customer = customers.add("Иван Тестовый", "+7 900 000 00 01", "ivan@example.com");
        customers.add("Анна Тестовая", "+7 900 000 00 02", "anna@example.com");
        var start = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES).plusHours(1);
        bookings.create(vip.id(), customer.id(), start, start.plusHours(3));
    }
}
