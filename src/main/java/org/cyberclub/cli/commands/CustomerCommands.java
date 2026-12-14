package org.cyberclub.cli.commands;

import org.cyberclub.cli.CommandRegistry;
import org.cyberclub.cli.ConsoleInput;
import org.cyberclub.cli.ConsoleView;
import org.cyberclub.service.CustomerService;

public final class CustomerCommands {
    private CustomerCommands() { }

    public static void register(CommandRegistry registry, ConsoleInput in, ConsoleView view, CustomerService service) {
        registry.register("customer add", "Зарегистрировать клиента", () -> {
            var customer = service.add(in.read("Имя: "), in.read("Телефон: "), in.read("Email: "));
            view.message("Клиент зарегистрирован.");
            view.customer(customer);
        });
        registry.register("customer list", "Список клиентов", () -> view.list(service.list(), view::customer));
        registry.register("customer find", "Найти клиента", () -> view.customer(service.find(in.id("ID клиента: "))));
        registry.register("customer delete", "Удалить клиента", () -> {
            service.delete(in.id("ID клиента: "));
            view.message("Клиент удалён.");
        });
    }
}
