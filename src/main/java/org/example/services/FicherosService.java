package org.example.services;

import org.example.models.CitaJson;
import org.example.models.ClienteJson;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Servicio de ficheros: lectura de {@code clientes.json} y generación de la agenda diaria.
 */
public class FicherosService {

    /**
     * H1. Carga en memoria los clientes del fichero JSON.
     *
     * @param archivo ruta del fichero JSON
     * @return lista de clientes con sus citas
     * @throws RuntimeException si no se puede leer el fichero
     */
    public List<ClienteJson> leerClientes(String archivo) {
        ObjectMapper mapper = new ObjectMapper();
        try (var reader = new FileReader(archivo)) {
            return mapper.readValue(reader, new TypeReference<ArrayList<ClienteJson>>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * H2. Genera el fichero {@code agenda_<fecha>.txt} con las citas del día indicado,
     * ordenadas por nombre de cliente. Si ese día no hay citas, el fichero lo indica.
     *
     * @param clientes clientes con sus citas
     * @param fecha    día de la agenda
     * @throws RuntimeException si no se puede escribir el fichero
     */
    public void generarAgenda(List<ClienteJson> clientes, LocalDate fecha) {
        String archivo = "agenda_" + fecha + ".txt";

        List<ClienteJson> ordenados = clientes.stream()
                .sorted(Comparator.comparing(ClienteJson::nombre))
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append("AGENDA DEL ").append(fecha).append("\n");
        sb.append("====================\n");

        int totalCitas = 0;
        for (ClienteJson cliente : ordenados) {
            for (CitaJson cita : cliente.citas()) {
                if (LocalDate.parse(cita.fecha()).equals(fecha)) {
                    sb.append(cliente.nombre()).append(" - ").append(cita.motivo()).append("\n");
                    totalCitas++;
                }
            }
        }

        if (totalCitas == 0) {
            sb.append("No hay citas para este día\n");
        }
        sb.append("\nTotal de citas: ").append(totalCitas).append("\n");

        try {
            Files.writeString(Path.of(archivo), sb.toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
