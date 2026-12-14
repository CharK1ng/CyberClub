package org.cyberclub.cli;

import java.io.PrintWriter;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import org.cyberclub.cli.commands.BookingCommands;
import org.cyberclub.cli.commands.ComputerCommands;
import org.cyberclub.cli.commands.CustomerCommands;
import org.cyberclub.service.BookingService;
import org.cyberclub.service.ComputerService;
import org.cyberclub.service.CustomerService;

public final class ConsoleApplication {
    private final ConsoleInput input;
    private final PrintWriter output;
    private final CommandRegistry registry = new CommandRegistry();
    private boolean running;

    public ConsoleApplication(Scanner scanner, PrintWriter output, ComputerService computers,
                              CustomerService customers, BookingService bookings) {
        this.input = new ConsoleInput(scanner, output);
        this.output = output;
        ConsoleView view = new ConsoleView(output);
        ComputerCommands.register(registry, input, view, computers);
        CustomerCommands.register(registry, input, view, customers);
        BookingCommands.register(registry, input, view, bookings);
        registry.register("help", "Список команд", () -> registry.printHelp(output));
        registry.register("exit", "Выход", () -> running = false);
    }

    public void run() {
        running = true;
        output.println("=== CyberClub | Управление компьютерным клубом ===");
        output.println("Введите help для просмотра команд. Данные сохраняются в PostgreSQL.");
        while (running) {
            try {
                String line = input.read("cyberclub> ");
                if (!line.isBlank()) {
                    registry.find(line).ifPresentOrElse(Command::execute,
                            () -> output.println("Неизвестная команда. Введите help."));
                }
            } catch (DateTimeParseException e) {
                output.println("Ошибка: используйте существующую дату в формате гггг-мм-дд чч:мм.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                output.println("Ошибка: " + e.getMessage());
            } catch (NoSuchElementException e) {
                running = false;
            }
            output.flush();
        }
        output.println("До свидания!");
        output.flush();
    }
}
