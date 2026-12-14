package org.cyberclub.repository;

import java.util.List;
import java.util.Optional;
import org.cyberclub.domain.Identifiable;

public interface Repository<T extends Identifiable> {
    long nextId();
    T save(T entity);
    Optional<T> findById(long id);
    List<T> findAll();
    boolean deleteById(long id);
}
