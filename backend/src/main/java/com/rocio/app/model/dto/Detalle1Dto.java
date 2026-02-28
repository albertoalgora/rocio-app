package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la hoja "Detalle1" del Excel.
 * Contiene el detalle de operaciones apuntadas para un expediente concreto.
 * Las cabeceras reales están en la fila 3 de la hoja.
 *
 * Columnas:
 *   A: REF EXPEDIENTE
 *   B: GTL OP
 *   C: FECHA
 *   D: AÑO APERTURA
 *   E: cuantas operaciones tenemos apuntadas nosotros
 *   F: ¿facturado?
 *   G: numero operación
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Detalle1Dto {

    private String refExpediente;          // A — REF EXPEDIENTE
    private Integer gtlOp;                 // B — GTL OP
    private String fecha;                  // C — FECHA (ISO: YYYY-MM-DD)
    private Integer anoApertura;           // D — AÑO APERTURA
    private Integer cantidadOperaciones;   // E — cuantas operaciones tenemos apuntadas nosotros
    private String facturado;              // F — ¿facturado?
    private String numeroOperacion;        // G — numero operación
}
