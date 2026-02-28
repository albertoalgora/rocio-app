package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Filtros para la vista "Dinamic facturado por siniestro".
 * Combina los slicers de las múltiples tablas dinámicas en la hoja.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiltrosDinamicSiniestroDto {

    private List<String> gtlOp;   // GTL_OP  — tipo de operación
    private List<String> gtlStro; // GTL_STRO — tipo de operación del siniestro
    private List<String> anoMes;  // AÑO_MES — periodo (yyyy-m)
    private List<String> gtl1Op;  // GTL_1OP — primera operación del siniestro
}
