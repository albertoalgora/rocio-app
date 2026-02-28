package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Respuesta paginada para la vista "Resumen facturado por siniestro".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginaResumenSiniestroDto {

    private List<ResumenFacturadoSiniestroDto> content;
    private long totalElements;
    private int  page;
    private int  size;
    private long totalPages;
}
