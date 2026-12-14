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
import org.cyberclub.repository.inmemory.InMemoryBookingRepository;
import org.cyberclub.repository.inmemory.InMemoryComputerRepository;
import org.cyberclub.repository.inmemory.InMemoryCustomerRepository;
import org.cyberclub.service.BookingService;
import org.cyberclub.service.ComputerService;
import org.cyberclub.service.CustomerService;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        var computerRepository = new InMemoryComputerRepository();
        var customerRepository = new InMemoryCustomerRepository();
        var bookingRepository = new InMemoryBookingRepository();
        var computers = new ComputerService(computerRepository, bookingRepository, clock);
        var customers = new CustomerService(customerRepository, bookingRepository);
        var bookings = new BookingService(bookingRepository, computerRepository, customerRepository, clock);
        if (args.length == 1 && args[0].equals("--demo")) {
            seedDemo(computers, customers, bookings, clock);
        } else if (args.length != 0) {
            System.err.println("Usage: java -jar cyberclub-1.0.0.jar [--demo]");
            return;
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
