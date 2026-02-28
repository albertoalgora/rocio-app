package com.rocio.app.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Respuesta paginada para el cruce de operaciones finalizadas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginaCruceDto {
    private List<CruceOpeFinalizadoDto> content;
    private long  totalElements;
    private int   page;
    private int   size;
    private long  totalPages;
}
