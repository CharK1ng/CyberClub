package org.cyberclub.cli.commands;

import org.cyberclub.cli.CommandRegistry;
import org.cyberclub.cli.ConsoleInput;
import org.cyberclub.cli.ConsoleView;
import org.cyberclub.domain.ComputerStatus;
import org.cyberclub.domain.ComputerZone;
import org.cyberclub.service.ComputerService;

public final class ComputerCommands {
    private ComputerCommands() { }

    public static void register(CommandRegistry registry, ConsoleInput in, ConsoleView view, ComputerService service) {
        registry.register("computer add", "Добавить компьютер", () -> {
            var computer = service.add(in.read("Название: "),
                    in.choice("Зона (STANDARD/VIP/PREMIUM): ", ComputerZone.class), in.money("Цена за час: "));
            view.message("Компьютер добавлен.");
            view.computer(computer);
        });
        registry.register("computer list", "Список компьютеров", () -> view.list(service.list(), view::computer));
        registry.register("computer find", "Найти компьютер", () -> view.computer(service.find(in.id("ID компьютера: "))));
        registry.register("computer status", "Изменить состояние компьютера", () -> view.computer(service.setStatus(
                in.id("ID компьютера: "), in.choice("Статус (AVAILABLE/MAINTENANCE): ", ComputerStatus.class))));
        registry.register("computer delete", "Удалить компьютер", () -> {
            service.delete(in.id("ID компьютера: "));
            view.message("Компьютер удалён.");
        });
    }
}
