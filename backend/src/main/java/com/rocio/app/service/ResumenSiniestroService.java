package com.rocio.app.service;

import com.rocio.app.model.dto.FiltrosResumenSiniestroDto;
import com.rocio.app.model.dto.PaginaResumenSiniestroDto;
import com.rocio.app.repository.ResumenSiniestroRepository;
import org.springframework.stereotype.Service;

@Service
public class ResumenSiniestroService {

    private final ResumenSiniestroRepository repository;

    public ResumenSiniestroService(ResumenSiniestroRepository repository) {
        this.repository = repository;
    }

    public FiltrosResumenSiniestroDto obtenerFiltros() {
        return repository.obtenerFiltros();
    }

    public PaginaResumenSiniestroDto buscar(
            String gtlOp, String gtl1Op, String anoMes, String gtl,
            int page, int size) {

        long total   = repository.contar(gtlOp, gtl1Op, anoMes, gtl);
        var  content = repository.buscar(gtlOp, gtl1Op, anoMes, gtl, page, size);
        long pages   = size > 0 ? (long) Math.ceil((double) total / size) : 0L;

        return PaginaResumenSiniestroDto.builder()
                .content(content)
                .totalElements(total)
                .page(page)
                .size(size)
                .totalPages(pages)
                .build();
    }
}
