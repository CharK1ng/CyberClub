package org.cyberclub.repository.inmemory;

import org.cyberclub.domain.Customer;
import org.cyberclub.repository.CustomerRepository;

public final class InMemoryCustomerRepository extends InMemoryRepository<Customer>
        implements CustomerRepository {
}
