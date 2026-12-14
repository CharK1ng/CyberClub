package org.cyberclub.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.cyberclub.domain.Booking;
import org.cyberclub.domain.BookingStatus;
import org.cyberclub.domain.Computer;
import org.cyberclub.domain.ComputerStatus;
import org.cyberclub.repository.BookingRepository;
import org.cyberclub.repository.ComputerRepository;
import org.cyberclub.repository.CustomerRepository;
import org.cyberclub.validation.Validation;

public final class BookingService {
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);
    private final BookingRepository bookings;
    private final ComputerRepository computers;
    private final CustomerRepository customers;
    private final Clock clock;

    public BookingService(BookingRepository bookings, ComputerRepository computers,
                          CustomerRepository customers, Clock clock) {
        this.bookings = bookings;
        this.computers = computers;
        this.customers = customers;
        this.clock = clock;
    }

    public Booking create(long computerId, long customerId, LocalDateTime start, LocalDateTime end) {
        Computer computer = requireAvailableComputer(computerId);
        Validation.id(customerId);
        customers.findById(customerId).orElseThrow(() -> new IllegalArgumentException("Клиент не найден: " + customerId));
        Validation.required(start, "Начало");
        Validation.required(end, "Конец");
        if (!end.isAfter(start) || start.isBefore(LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES))) {
            throw new IllegalArgumentException("Период должен быть в настоящем или будущем; конец позже начала");
        }
        if (bookings.findAll().stream().anyMatch(b -> b.computerId() == computerId
                && b.blocksReservation() && b.overlaps(start, end))) {
            throw new IllegalStateException("Компьютер уже забронирован на этот период");
        }
        BigDecimal price = computer.hourlyRate().multiply(BigDecimal.valueOf(Duration.between(start, end).toMinutes()))
                .divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);
        return bookings.save(new Booking(bookings.nextId(), computerId, customerId, start, end, price,
                BookingStatus.RESERVED));
    }

    public Booking find(long id) {
        Validation.id(id);
        return bookings.findById(id).orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено: " + id));
    }

    public List<Booking> list() {
        return bookings.findAll();
    }

    public Booking start(long id) {
        Booking booking = find(id);
        LocalDateTime now = LocalDateTime.now(clock);
        if (now.isBefore(booking.startTime()) || !now.isBefore(booking.endTime())) {
            throw new IllegalStateException("Начать сеанс можно только в интервале бронирования");
        }
        requireAvailableComputer(booking.computerId());
        if (bookings.findAll().stream().anyMatch(b -> b.id() != id && b.computerId() == booking.computerId()
                && b.status() == BookingStatus.ACTIVE)) {
            throw new IllegalStateException("На компьютере уже идёт другой сеанс");
        }
        return bookings.save(booking.withStatus(BookingStatus.ACTIVE));
    }

    public Booking finish(long id) {
        return bookings.save(find(id).withStatus(BookingStatus.COMPLETED));
    }

    public Booking cancel(long id) {
        return bookings.save(find(id).withStatus(BookingStatus.CANCELLED));
    }

    private Computer requireAvailableComputer(long id) {
        Validation.id(id);
        Computer computer = computers.findById(id).orElseThrow(() -> new IllegalArgumentException("Компьютер не найден: " + id));
        if (computer.status() == ComputerStatus.MAINTENANCE) {
            throw new IllegalStateException("Компьютер на техническом обслуживании");
        }
        return computer;
    }
}
