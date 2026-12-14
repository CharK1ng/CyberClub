package org.cyberclub.repository.jdbc;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.cyberclub.database.Database;
import org.cyberclub.domain.Customer;
import org.cyberclub.repository.CustomerRepository;

public final class JdbcCustomerRepository extends JdbcRepository<Customer> implements CustomerRepository {
    public JdbcCustomerRepository(Database database) {
        super(database, "customers", "id, name, phone, email", """
                INSERT INTO customers (id, name, phone, email) VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, phone = EXCLUDED.phone, email = EXCLUDED.email
                """);
    }

    @Override
    protected void bind(PreparedStatement statement, Customer entity) throws SQLException {
        statement.setLong(1, entity.id());
        statement.setString(2, entity.name());
        statement.setString(3, entity.phone());
        statement.setString(4, entity.email());
    }

    @Override
    protected Customer map(ResultSet row) throws SQLException {
        return new Customer(row.getLong("id"), row.getString("name"), row.getString("phone"), row.getString("email"));
    }
}
