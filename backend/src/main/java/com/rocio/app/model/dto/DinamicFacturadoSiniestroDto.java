package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la hoja "Dinamic facturado por siniestro" del Excel.
 * Contiene múltiples tablas dinámicas en la misma hoja.
 * Este DTO representa la estructura de la tabla principal (columnas A-B)
 * y la tabla extendida (columnas N-P) que incluye también el contador de operaciones.
 *
 * Filtros comunes: GTL_OP, GTL_STRO, GTL, AÑO_MES, FACTURACION, GTL_1OP, n
 *
 * Cabeceras de datos:
 *   — Tabla izquierda (cols A-B, fila 7+):
 *       Etiquetas de fila  → refExpediente
 *       Suma de FACTURACION
 *   — Tabla extendida (cols N-P, fila 7+):
 *       Etiquetas de fila  → refExpediente
 *       Suma de FACTURACION
 *       Suma de n           → sumaNumeroOperaciones
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DinamicFacturadoSiniestroDto {

    private String  refExpediente;   // Etiquetas de fila (REF EXPEDIENTE)
    private Double  sumaFacturacion; // Suma de FACTURACION
    private Long    cuentaN;         // COUNT(n) — número de operaciones
    private Double  sumaN;           // SUM(n)   — suma de los números de operación
}
