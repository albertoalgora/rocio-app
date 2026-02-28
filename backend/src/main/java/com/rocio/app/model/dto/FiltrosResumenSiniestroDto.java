package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Filtros para la vista "Resumen facturado por siniestro".
 * Valores distintos de cada combo que la tabla dinámica Excel expone como slicers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiltrosResumenSiniestroDto {

    private List<String> gtlOp;   // GTL_OP  — tipo de operación
    private List<String> gtl1Op;  // GTL_1OP — primera operación del siniestro
    private List<String> anoMes;  // AÑO_MES — periodo (yyyy-m)
    private List<String> gtl;     // GTL     — código gestor
}
