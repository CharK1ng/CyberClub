package org.cyberclub.repository.inmemory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.cyberclub.domain.Identifiable;
import org.cyberclub.repository.Repository;
import org.cyberclub.validation.Validation;

public abstract class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final Map<Long, T> entities = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public long nextId() {
        return nextId++;
    }

    @Override
    public T save(T entity) {
        Validation.required(entity, "Сущность");
        entities.put(entity.id(), entity);
        nextId = Math.max(nextId, entity.id() + 1);
        return entity;
    }

    @Override
    public Optional<T> findById(long id) {
        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(entities.values());
    }

    @Override
    public boolean deleteById(long id) {
        return entities.remove(id) != null;
    }
}
