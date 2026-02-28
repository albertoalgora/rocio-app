package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la hoja "Resumen facturado por siniestro" del Excel.
 * Tabla dinámica que agrega la facturación total por referencia de expediente.
 *
 * Filtros de la tabla dinámica: GTL_OP, GTL_1OP, AÑO_MES, GTL, FACTURACION
 *
 * Cabeceras de datos (fila 7):
 *   A: Etiquetas de fila  → refExpediente
 *   B: Suma de FACTURACION
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenFacturadoSiniestroDto {

    private String refExpediente;  // A — Etiquetas de fila (REF EXPEDIENTE)
    private Long   sumaFacturacion; // B — Suma de FACTURACION
}
