package org.example.repository;

import org.example.models.Cliente;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de {@link Cliente} con Hibernate.
 */
public class ClienteRepository implements ServiceRepository<Cliente, Integer> {

    private final SessionFactory sessionFactory;

    public ClienteRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Cliente> findById(Integer id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession()
                        .find(Cliente.class, id)
        );
    }

    @Override
    public List<Cliente> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Cliente", Cliente.class)
                .list();
    }

    @Override
    public Cliente save(Cliente entity) {
        var session = sessionFactory.getCurrentSession();
        if (entity.getId() != null && session.find(Cliente.class, entity.getId()) != null) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Cliente entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }
}
