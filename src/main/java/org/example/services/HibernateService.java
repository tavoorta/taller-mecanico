package org.example.services;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repository.CitaRepository;
import org.example.repository.ClienteRepository;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio Hibernate: alta de clientes con citas, consulta de fichas, corrección de citas y
 * listado de citas caras. Cada método abre y cierra su propia transacción.
 */
public class HibernateService {

    private final SessionFactory sessionFactory;
    private final ClienteRepository clienteRepository;
    private final CitaRepository citaRepository;

    public HibernateService(SessionFactory sessionFactory, ClienteRepository clienteRepository, CitaRepository citaRepository) {
        this.sessionFactory = sessionFactory;
        this.clienteRepository = clienteRepository;
        this.citaRepository = citaRepository;
    }

    /**
     * H6. Guarda un cliente nuevo junto con sus citas en una sola operación.
     *
     * @param cliente cliente nuevo
     * @param citas   citas del cliente
     * @return el cliente guardado, con su identificador
     * @throws NullPointerException     si el cliente o la lista de citas son {@code null}
     * @throws IllegalArgumentException si falta algún dato obligatorio
     */
    public Cliente guardarClienteConCitas(Cliente cliente, List<Cita> citas) {
        if (cliente == null || citas == null) {
            throw new NullPointerException("cliente and citas cannot be null");
        }
        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new IllegalArgumentException("nombre cannot be empty");
        }
        if (cliente.getTipo() == null || cliente.getTipo().isBlank()) {
            throw new IllegalArgumentException("tipo cannot be empty");
        }
        if (cliente.getPersonaContacto() == null || cliente.getPersonaContacto().isBlank()) {
            throw new IllegalArgumentException("personaContacto cannot be empty");
        }
        for (Cita cita : citas) {
            if (cita.getFecha() == null || cita.getImporte() == null) {
                throw new IllegalArgumentException("fecha and importe cannot be empty");
            }
        }

        for (Cita cita : citas) {
            cliente.addCita(cita);
        }

        var session = sessionFactory.getCurrentSession();
        session.beginTransaction();
        try {
            clienteRepository.save(cliente);
            for (Cita cita : citas) {
                citaRepository.save(cita);
            }
            session.getTransaction().commit();
        } catch (RuntimeException e) {
            session.getTransaction().rollback();
            throw e;
        }
        return cliente;
    }

    /**
     * H7. Devuelve la ficha completa de un cliente con todas sus citas.
     *
     * @param idCliente identificador del cliente
     * @return el cliente con sus citas
     * @throws NullPointerException     si el identificador es {@code null}
     * @throws IllegalArgumentException si el cliente no existe
     */
    public Cliente buscarFichaCompleta(Integer idCliente) {
        if (idCliente == null) {
            throw new NullPointerException("idCliente cannot be null");
        }

        Cliente salida;
        sessionFactory.getCurrentSession().beginTransaction();
        salida = clienteRepository.findById(idCliente).orElse(null);
        sessionFactory.getCurrentSession().getTransaction().commit();

        if (salida == null) {
            throw new IllegalArgumentException("cliente " + idCliente + " does not exist");
        }
        return salida;
    }

    /**
     * H8. Pasa una cita a otro cliente conservando su fecha, motivo e importe.
     *
     * @param idCita           identificador de la cita
     * @param idClienteDestino identificador del cliente de destino
     * @throws NullPointerException     si algún identificador es {@code null}
     * @throws IllegalArgumentException si la cita o el cliente de destino no existen
     */
    public void moverCita(Integer idCita, Integer idClienteDestino) {
        if (idCita == null || idClienteDestino == null) {
            throw new NullPointerException("idCita and idClienteDestino cannot be null");
        }

        Cita cita;
        Cliente destino;
        sessionFactory.getCurrentSession().beginTransaction();
        cita = citaRepository.findById(idCita).orElse(null);
        destino = clienteRepository.findById(idClienteDestino).orElse(null);

        if (cita != null && destino != null) {
            cita.getCliente().removeCita(cita);
            destino.addCita(cita);
        }
        sessionFactory.getCurrentSession().getTransaction().commit();

        if (cita == null) {
            throw new IllegalArgumentException("cita " + idCita + " does not exist");
        }
        if (destino == null) {
            throw new IllegalArgumentException("cliente " + idClienteDestino + " does not exist");
        }
    }

    /**
     * H9. Lista las citas cuyo importe supera el indicado, de mayor a menor importe.
     *
     * @param importeMinimo importe que deben superar
     * @return lista de citas, cada una con su cliente
     * @throws NullPointerException si el importe es {@code null}
     */
    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        if (importeMinimo == null) {
            throw new NullPointerException("importeMinimo cannot be null");
        }

        List<Cita> salida;
        sessionFactory.getCurrentSession().beginTransaction();
        salida = citaRepository.buscarCitasMayoresQue(importeMinimo);
        sessionFactory.getCurrentSession().getTransaction().commit();
        return salida;
    }
}
