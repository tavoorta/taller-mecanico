package org.example.models;

import java.util.List;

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
