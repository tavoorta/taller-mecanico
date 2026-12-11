package org.example;

import org.example.models.ClienteJson;
import org.example.services.FicherosService;
import org.example.services.JdbcService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {

    static void main() {

        FicherosService ficherosService = new FicherosService();

        // ---------- H1 leerClientes ----------
        System.out.println("\n=== H1 leerClientes ===");

        List<ClienteJson> clientes = ficherosService.leerClientes("clientes.json");
        for (ClienteJson cliente : clientes) {
            System.out.println(cliente.nombre() + " (" + cliente.tipo() + ") - "
                    + cliente.citas().size() + " citas");
        }
        System.out.println("Total de clientes: " + clientes.size());

        // ---------- H2 generarAgenda ----------
        System.out.println("\n=== H2 generarAgenda ===");

        ficherosService.generarAgenda(clientes, LocalDate.of(2026, 2, 18));
        System.out.println("Agenda generada: agenda_2026-02-18.txt");

        // Caso sin citas: se genera el fichero y lo indica
        ficherosService.generarAgenda(clientes, LocalDate.of(2026, 12, 25));
        System.out.println("Agenda generada: agenda_2026-12-25.txt");

        JdbcService jdbcService = new JdbcService(DataSourceFactory.getDataSource());

        // ---------- H3 importarClientes ----------
        System.out.println("\n=== H3 importarClientes ===");

        int insertados = jdbcService.importarClientes(clientes);
        System.out.println("Clientes insertados: " + insertados);

        // Segunda vez seguida: ya existen todos, inserta 0
        insertados = jdbcService.importarClientes(clientes);
        System.out.println("Clientes insertados (segunda vez): " + insertados);

        // ---------- H4 registrarCita ----------
        System.out.println("\n=== H4 registrarCita ===");

        jdbcService.registrarCita(1L, LocalDate.of(2026, 12, 15), "Cambio de aceite", new BigDecimal("90.00"));
        System.out.println("Cita registrada para el cliente 1");

        // ---------- H5 facturacionPorCliente ----------
        System.out.println("\n=== H5 facturacionPorCliente ===");

        jdbcService.facturacionPorCliente().forEach((idCliente, total) ->
                System.out.println("Cliente " + idCliente + ": " + total + " €"));
    }
}
