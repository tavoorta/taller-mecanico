package org.example;

import org.example.models.ClienteJson;
import org.example.services.FicherosService;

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
    }
}
