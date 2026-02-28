package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la vista "Resumen Facturado ope finalizado" (Análisis cruce fichero Alex).
 * Agrupa la información de FACTURACION_GAB_LISTADO por año de apertura.
 *
 * Fórmulas Excel equivalentes:
 *   AÑO APERTURA      → YEAR(FALTAOP)  = CAST(SUBSTR(FALTAOP,1,4) AS INTEGER)
 *   totalOperaciones  → COUNT(*) agrupado por año
 *   sumaFacturacion   → SUM(FACTURACION) agrupado por año
 *
 * Filtros disponibles: GTL_OP, AÑO_MES, TIPO_EMISOR, TIPO_USUFIN
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenOpeDto {

    private Integer anoApertura;      // YEAR(FALTAOP) — eje de la tabla dinámica
    private Long    totalOperaciones; // COUNT(*) — número de filas en ese año
    private Long    sumaFacturacion;  // SUM(FACTURACION) — total facturado en ese año
}
