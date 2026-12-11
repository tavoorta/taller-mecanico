package org.example.repository;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones básicas de acceso a datos con Hibernate.
 * <p>
 * Las implementaciones usan la sesión actual y no gestionan transacciones.
 * </p>
 *
 * @param <T>  tipo de la entidad
 * @param <ID> tipo del identificador
 */
public interface ServiceRepository<T, ID> {

    /**
     * Busca una entidad por su identificador.
     *
     * @param id identificador de la entidad
     * @return la entidad, o vacío si no existe
     */
    Optional<T> findById(ID id);

    /**
     * Devuelve todas las entidades.
     *
     * @return lista de entidades
     */
    List<T> findAll();

    /**
     * Inserta la entidad si es nueva o la actualiza si ya existe.
     *
     * @param entity entidad a guardar
     * @return la entidad guardada
     */
    T save(T entity);

    /**
     * Elimina una entidad.
     *
     * @param entity entidad a eliminar
     */
    void delete(T entity);
}
