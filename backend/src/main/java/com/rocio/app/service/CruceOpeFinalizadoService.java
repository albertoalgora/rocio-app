package com.rocio.app.service;

import com.rocio.app.model.dto.FiltrosCruceDto;
import com.rocio.app.model.dto.PaginaCruceDto;
import com.rocio.app.repository.CruceOpeFinalizadoRepository;
import org.springframework.stereotype.Service;

@Service
public class CruceOpeFinalizadoService {

    private final CruceOpeFinalizadoRepository repository;

    public CruceOpeFinalizadoService(CruceOpeFinalizadoRepository repository) {
        this.repository = repository;
    }

    public FiltrosCruceDto obtenerFiltros() {
        return repository.obtenerFiltros();
    }

    public PaginaCruceDto buscarCruce(
            String gtlOp, String anoMes, String tipoEmisor, String tipoUsufin,
            int page, int size) {

        long total   = repository.contarCruce(gtlOp, anoMes, tipoEmisor, tipoUsufin);
        var  content = repository.buscarCruce(gtlOp, anoMes, tipoEmisor, tipoUsufin, page, size);
        long pages   = size > 0 ? (long) Math.ceil((double) total / size) : 0L;

        return PaginaCruceDto.builder()
                .content(content)
                .totalElements(total)
                .page(page)
                .size(size)
                .totalPages(pages)
                .build();
    }
}
