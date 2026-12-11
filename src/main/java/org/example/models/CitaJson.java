package org.example.models;

import java.math.BigDecimal;

/**
 * Cita tal como se lee del fichero {@code clientes.json}.
 *
 * @param id      identificador de la cita en el fichero
 * @param fecha   fecha en formato {@code yyyy-MM-dd}
 * @param motivo  motivo de la cita
 * @param importe importe de la cita
 */
public record CitaJson(
        Integer id,
        String fecha,
        String motivo,
        BigDecimal importe
) {
}
