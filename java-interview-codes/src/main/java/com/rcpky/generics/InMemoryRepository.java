package com.rcpky.generics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class InMemoryRepository<ID, T> implements Repository<ID, T> {

    private final Map<ID, T> repository = new HashMap<>();

    @Override
    public void save(ID id, T entity) {
        repository.put(id, entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(repository.get(id));
    }

    @Override
    public void deleteById(ID id) {
        repository.remove(id);
    }

    @Override
    public List<T> findAll() {
        return repository.values().stream().collect(Collectors.toList());
    }
}
