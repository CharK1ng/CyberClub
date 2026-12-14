package org.cyberclub.service;

import java.util.List;
import org.cyberclub.domain.Customer;
import org.cyberclub.repository.BookingRepository;
import org.cyberclub.repository.CustomerRepository;
import org.cyberclub.validation.Validation;

public final class CustomerService {
    private final CustomerRepository customers;
    private final BookingRepository bookings;

    public CustomerService(CustomerRepository customers, BookingRepository bookings) {
        this.customers = customers;
        this.bookings = bookings;
    }

    public Customer add(String name, String phone, String email) {
        String cleanEmail = Validation.email(email);
        if (customers.findAll().stream().anyMatch(c -> c.email().equalsIgnoreCase(cleanEmail))) {
            throw new IllegalArgumentException("Клиент с таким email уже существует");
        }
        return customers.save(new Customer(customers.nextId(), name, phone, cleanEmail));
    }

    public Customer find(long id) {
        Validation.id(id);
        return customers.findById(id).orElseThrow(() -> new IllegalArgumentException("Клиент не найден: " + id));
    }

    public List<Customer> list() {
        return customers.findAll();
    }

    public void delete(long id) {
        find(id);
        if (bookings.findAll().stream().anyMatch(b -> b.customerId() == id)) {
            throw new IllegalStateException("Нельзя удалить клиента с историей бронирований");
        }
        customers.deleteById(id);
    }
}
