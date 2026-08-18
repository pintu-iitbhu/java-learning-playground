package com.rcpky.generics;

import java.util.List;
import java.util.Optional;

public interface Repository<ID, T> {

    void save(ID id, T entity);

    Optional<T> findById(ID id);

    void deleteById(ID id);

    List<T> findAll();
}
