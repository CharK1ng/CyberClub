package org.cyberclub.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.cyberclub.domain.BookingStatus;
import org.cyberclub.domain.Computer;
import org.cyberclub.domain.ComputerStatus;
import org.cyberclub.domain.ComputerZone;
import org.cyberclub.repository.BookingRepository;
import org.cyberclub.repository.ComputerRepository;
import org.cyberclub.validation.Validation;

public final class ComputerService {
    private final ComputerRepository computers;
    private final BookingRepository bookings;
    private final Clock clock;

    public ComputerService(ComputerRepository computers, BookingRepository bookings, Clock clock) {
        this.computers = computers;
        this.bookings = bookings;
        this.clock = clock;
    }

    public Computer add(String name, ComputerZone zone, BigDecimal hourlyRate) {
        String cleanName = Validation.text(name, "Название компьютера");
        if (computers.findAll().stream().anyMatch(c -> c.name().equalsIgnoreCase(cleanName))) {
            throw new IllegalArgumentException("Компьютер с таким названием уже существует");
        }
        return computers.save(new Computer(computers.nextId(), cleanName, zone, hourlyRate,
                ComputerStatus.AVAILABLE));
    }

    public Computer find(long id) {
        Validation.id(id);
        return computers.findById(id).orElseThrow(() -> new IllegalArgumentException("Компьютер не найден: " + id));
    }

    public List<Computer> list() {
        return computers.findAll();
    }

    public Computer setStatus(long id, ComputerStatus status) {
        Computer computer = find(id);
        LocalDateTime now = LocalDateTime.now(clock);
        if (status == ComputerStatus.MAINTENANCE && bookings.findAll().stream().anyMatch(b ->
                b.computerId() == id && (b.status() == BookingStatus.ACTIVE
                || (b.status() == BookingStatus.RESERVED && b.endTime().isAfter(now))))) {
            throw new IllegalStateException("Есть активные или предстоящие бронирования");
        }
        return computers.save(computer.withStatus(status));
    }

    public void delete(long id) {
        find(id);
        if (bookings.findAll().stream().anyMatch(b -> b.computerId() == id)) {
            throw new IllegalStateException("Нельзя удалить компьютер с историей бронирований");
        }
        computers.deleteById(id);
    }
}
