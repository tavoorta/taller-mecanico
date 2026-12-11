package org.example.models;

import java.util.List;

/**
 * Cliente tal como se lee del fichero {@code clientes.json}, con sus citas.
 *
 * @param id               identificador del cliente en el fichero
 * @param nombre           nombre del cliente
 * @param tipo             particular o empresa
 * @param fechaAlta        fecha de alta en formato {@code yyyy-MM-dd}
 * @param personaContacto  persona de contacto
 * @param telefonoContacto teléfono de contacto
 * @param ultimaCita       fecha de la última cita en formato {@code yyyy-MM-dd}, o {@code null}
 * @param citas            citas del cliente
 */
public record ClienteJson(
        Integer id,
        String nombre,
        String tipo,
        String fechaAlta,
        String personaContacto,
        String telefonoContacto,
        String ultimaCita,
        List<CitaJson> citas
) {
}
