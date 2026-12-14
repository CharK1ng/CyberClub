package org.cyberclub.domain;

import java.math.BigDecimal;
import org.cyberclub.validation.Validation;

public record Computer(long id, String name, ComputerZone zone,
                       BigDecimal hourlyRate, ComputerStatus status) implements Identifiable {
    public Computer {
        Validation.id(id);
        name = Validation.text(name, "Название компьютера");
        Validation.required(zone, "Зона");
        hourlyRate = Validation.money(hourlyRate, false);
        Validation.required(status, "Статус компьютера");
    }

    public Computer withStatus(ComputerStatus newStatus) {
        return new Computer(id, name, zone, hourlyRate, newStatus);
    }
}
