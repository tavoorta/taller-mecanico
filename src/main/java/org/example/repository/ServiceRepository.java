package org.example.repository;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository<T, ID> {

    Optional<T> findById(ID id);

    List<T> findAll();

    T save(T entity);

    void delete(T entity);
}
