package org.cyberclub.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.cyberclub.validation.Validation;

public record Booking(long id, long computerId, long customerId,
                      LocalDateTime startTime, LocalDateTime endTime,
                      BigDecimal totalPrice, BookingStatus status) implements Identifiable {
    public Booking {
        Validation.id(id);
        Validation.id(computerId);
        Validation.id(customerId);
        Validation.required(startTime, "Начало");
        Validation.required(endTime, "Конец");
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Конец должен быть позже начала");
        }
        if (startTime.getSecond() != 0 || startTime.getNano() != 0
                || endTime.getSecond() != 0 || endTime.getNano() != 0) {
            throw new IllegalArgumentException("Время задаётся с точностью до минуты");
        }
        totalPrice = Validation.money(totalPrice, true);
        Validation.required(status, "Статус бронирования");
    }

    public boolean overlaps(LocalDateTime start, LocalDateTime end) {
        return startTime.isBefore(end) && endTime.isAfter(start);
    }

    public boolean blocksReservation() {
        return status == BookingStatus.RESERVED || status == BookingStatus.ACTIVE;
    }

    public Booking withStatus(BookingStatus newStatus) {
        boolean allowed = switch (status) {
            case RESERVED -> newStatus == BookingStatus.ACTIVE || newStatus == BookingStatus.CANCELLED;
            case ACTIVE -> newStatus == BookingStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new IllegalStateException("Недопустимый переход: " + status + " -> " + newStatus);
        }
        return new Booking(id, computerId, customerId, startTime, endTime, totalPrice, newStatus);
    }
}
