package org.example.repository;

import org.example.models.Cita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de {@link Cita} con Hibernate.
 */
public class CitaRepository implements ServiceRepository<Cita, Integer> {

    private final SessionFactory sessionFactory;

    public CitaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Cita> findById(Integer id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession()
                        .find(Cita.class, id)
        );
    }

    @Override
    public List<Cita> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Cita", Cita.class)
                .list();
    }

    @Override
    public Cita save(Cita entity) {
        var session = sessionFactory.getCurrentSession();
        if (entity.getId() != null && session.find(Cita.class, entity.getId()) != null) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Cita entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca las citas cuyo importe supera el indicado, ordenadas de mayor a menor importe.
     *
     * @param importeMinimo importe que deben superar
     * @return lista de citas ordenada de mayor a menor importe
     */
    public List<Cita> buscarCitasMayoresQue(BigDecimal importeMinimo) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "from Cita c where c.importe > :importe " +
                        "order by c.importe desc",
                        Cita.class)
                .setParameter("importe", importeMinimo)
                .list();
    }
}
