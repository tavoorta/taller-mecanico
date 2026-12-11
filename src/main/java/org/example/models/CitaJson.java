package org.example.models;

import java.math.BigDecimal;

public record CitaJson(
        Integer id,
        String fecha,
        String motivo,
        BigDecimal importe
) {
}
