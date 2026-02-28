package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Valores disponibles para los combos del cruce de operaciones.
 * Se obtienen con DISTINCT desde FACTURACION_GAB_LISTADO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiltrosCruceDto {
    private List<String> gtlOp;       // valores distintos de GTL_OP
    private List<String> anoMes;      // valores distintos de ANO_MES (ordenados cronológicamente)
    private List<String> tipoEmisor;  // valores distintos de TIPO_EMISOR
    private List<String> tipoUsufin;  // valores distintos de TIPO_USUFIN
}
