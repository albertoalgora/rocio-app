package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la hoja "Cruce con fichero ope finalizad" del Excel.
 * Cada fila representa una operación de FACTURACION_GAB_LISTADO con columnas
 * calculadas equivalentes a las fórmulas Excel del cruce:
 *
 *   A  REF EXPEDIENTE      → refstro
 *   B  GTL OP              → gtlOp
 *   C  FECHA               → fecha  (FALTAOP)
 *   D  AÑO APERTURA        → anoApertura  (YEAR de FALTAOP)
 *   E  cuantas operaciones → cantidadOperaciones  (COUNTIF ≡ COUNT OVER PARTITION refstro)
 *   F  ¿facturado?         → sumaFacturacion      (VLOOKUP resumen ≡ SUM FACTURACION OVER PARTITION refstro)
 *   G  numero operación    → numeroOperacion      (VLOOKUP col N ≡ campo n)
 *   H  año fecha operación → anoFechaOperacion    (YEAR de FALTAOP)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CruceOpeFinalizadoDto {

    private String  refstro;     // A — REF EXPEDIENTE
    private String  gtlOp;       // B — GTL OP
    private String  fecha;       // C — FALTAOP (ISO: YYYY-MM-DD)
    private Integer anoApertura; // D — AÑO APERTURA (YEAR de FALTAOP)

    /** Total de filas con los filtros activos. Uso interno para el paginador; no se expone en la API. */
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Long totalRows;
}
