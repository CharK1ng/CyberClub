package org.cyberclub.cli.commands;

import org.cyberclub.cli.CommandRegistry;
import org.cyberclub.cli.ConsoleInput;
import org.cyberclub.cli.ConsoleView;
import org.cyberclub.service.BookingService;

public final class BookingCommands {
    private BookingCommands() { }

    public static void register(CommandRegistry registry, ConsoleInput in, ConsoleView view, BookingService service) {
        registry.register("booking create", "Создать бронирование", () -> {
            var booking = service.create(in.id("ID компьютера: "), in.id("ID клиента: "),
                    in.dateTime("Начало"), in.dateTime("Конец"));
            view.message("Бронирование создано.");
            view.booking(booking);
        });
        registry.register("booking list", "Список бронирований", () -> view.list(service.list(), view::booking));
        registry.register("booking find", "Найти бронирование", () -> view.booking(service.find(in.id("ID бронирования: "))));
        registry.register("booking start", "Начать сеанс", () -> view.booking(service.start(in.id("ID бронирования: "))));
        registry.register("booking finish", "Завершить сеанс", () -> view.booking(service.finish(in.id("ID бронирования: "))));
        registry.register("booking cancel", "Отменить бронирование", () -> view.booking(service.cancel(in.id("ID бронирования: "))));
    }
}
