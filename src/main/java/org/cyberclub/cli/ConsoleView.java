package org.cyberclub.cli;

import java.io.PrintWriter;
import java.util.List;
import java.util.function.Consumer;
import org.cyberclub.domain.Booking;
import org.cyberclub.domain.Computer;
import org.cyberclub.domain.Customer;

public final class ConsoleView {
    private final PrintWriter output;

    public ConsoleView(PrintWriter output) {
        this.output = output;
    }

    public void computer(Computer c) {
        output.printf("#%d | %s | %s | %s руб./час | %s%n", c.id(), c.name(), c.zone(),
                c.hourlyRate().toPlainString(), c.status());
    }

    public void customer(Customer c) {
        output.printf("#%d | %s | %s | %s%n", c.id(), c.name(), c.phone(), c.email());
    }

    public void booking(Booking b) {
        output.printf("#%d | ПК #%d | клиент #%d | %s — %s | %s руб. | %s%n",
                b.id(), b.computerId(), b.customerId(), b.startTime().format(ConsoleInput.DATE_TIME),
                b.endTime().format(ConsoleInput.DATE_TIME), b.totalPrice().toPlainString(), b.status());
    }

    public <T> void list(List<T> items, Consumer<T> formatter) {
        if (items.isEmpty()) {
            output.println("Список пуст.");
        } else {
            items.forEach(formatter);
            output.println("Всего: " + items.size());
        }
    }

    public void message(String text) {
        output.println(text);
    }
}
