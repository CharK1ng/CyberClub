package org.cyberclub.domain;

import org.cyberclub.validation.Validation;

public record Customer(long id, String name, String phone, String email) implements Identifiable {
    public Customer {
        Validation.id(id);
        name = Validation.text(name, "Имя клиента");
        phone = Validation.phone(phone);
        email = Validation.email(email);
    }
}
