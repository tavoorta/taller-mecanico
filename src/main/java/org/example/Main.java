package org.example;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.models.ClienteJson;
import org.example.repository.CitaRepository;
import org.example.repository.ClienteRepository;
import org.example.services.FicherosService;
import org.example.services.HibernateService;
import org.example.services.JdbcService;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Punto de entrada de la aplicación. Ejecuta en orden las historias de usuario H1 a H9,
 * partiendo de la base de datos vacía.
 */
public class Main {

    static void main() {

        FicherosService ficherosService = new FicherosService();

        System.out.println("\n=== H1 leerClientes ===");

        List<ClienteJson> clientes = ficherosService.leerClientes("clientes.json");
        for (ClienteJson cliente : clientes) {
            System.out.println(cliente.nombre() + " (" + cliente.tipo() + ") - "
                    + cliente.citas().size() + " citas");
        }
        System.out.println("Total de clientes: " + clientes.size());

        System.out.println("\n=== H2 generarAgenda ===");

        ficherosService.generarAgenda(clientes, LocalDate.of(2026, 2, 18));
        System.out.println("Agenda generada: agenda_2026-02-18.txt");

        ficherosService.generarAgenda(clientes, LocalDate.of(2026, 12, 25));
        System.out.println("Agenda generada: agenda_2026-12-25.txt");

        JdbcService jdbcService = new JdbcService(DataSourceFactory.getDataSource());

        System.out.println("\n=== H3 importarClientes ===");

        int insertados = jdbcService.importarClientes(clientes);
        System.out.println("Clientes insertados: " + insertados);

        insertados = jdbcService.importarClientes(clientes);
        System.out.println("Clientes insertados (segunda vez): " + insertados);

        System.out.println("\n=== H4 registrarCita ===");

        jdbcService.registrarCita(1L, LocalDate.of(2026, 12, 15), "Cambio de aceite", new BigDecimal("90.00"));
        System.out.println("Cita registrada para el cliente 1");

        System.out.println("\n=== H5 facturacionPorCliente ===");

        jdbcService.facturacionPorCliente().forEach((idCliente, total) ->
                System.out.println("Cliente " + idCliente + ": " + total + " €"));

        SessionFactory sessionFactory = ServiceProvider.getSessionFactory();
        ClienteRepository clienteRepository = new ClienteRepository(sessionFactory);
        CitaRepository citaRepository = new CitaRepository(sessionFactory);
        HibernateService hibernateService = new HibernateService(sessionFactory, clienteRepository, citaRepository);

        System.out.println("\n=== H6 guardarClienteConCitas ===");

        Cliente pardo = crearCliente("Hermanos Pardo", "Empresa", "Luis Pardo", "611222333");
        List<Cita> citasPardo = new ArrayList<>();
        citasPardo.add(crearCita(LocalDate.of(2025, 3, 5), "Cambio de aceite", "85.00"));
        citasPardo.add(crearCita(LocalDate.of(2026, 6, 10), "Cambio de correa de distribución", "520.00"));
        hibernateService.guardarClienteConCitas(pardo, citasPardo);
        System.out.println("Guardado: " + pardo + " con " + citasPardo.size() + " citas");

        System.out.println("\n=== H7 buscarFichaCompleta ===");

        Cliente ficha = hibernateService.buscarFichaCompleta(pardo.getId());
        System.out.println(ficha);
        for (Cita cita : ficha.getCitas()) {
            System.out.println("   " + cita.getFecha() + " | " + cita.getMotivo() + " | " + cita.getImporte());
        }

        System.out.println("\n=== H8 moverCita ===");

        Integer idCitaMovida = citasPardo.get(0).getId();
        hibernateService.moverCita(idCitaMovida, 1);
        System.out.println("Cita " + idCitaMovida + " movida al cliente 1");

        System.out.println("\n=== H9 citasCaras (más de 200) ===");

        for (Cita cita : hibernateService.citasCaras(new BigDecimal("200"))) {
            System.out.println(cita.getFecha() + " | " + cita.getMotivo() + " | " + cita.getImporte()
                    + " | " + cita.getCliente().getNombre() + " | " + cita.getCliente().getPersonaContacto());
        }
    }

    private static Cliente crearCliente(String nombre, String tipo, String personaContacto, String telefono) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setTipo(tipo);
        cliente.setFechaAlta(LocalDate.now());
        cliente.setPersonaContacto(personaContacto);
        cliente.setTelefonoContacto(telefono);
        return cliente;
    }

    private static Cita crearCita(LocalDate fecha, String motivo, String importe) {
        Cita cita = new Cita();
        cita.setFecha(fecha);
        cita.setMotivo(motivo);
        cita.setImporte(new BigDecimal(importe));
        return cita;
    }
}
