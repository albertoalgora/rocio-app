package com.rocio.app.service;

import com.rocio.app.model.dto.FiltrosDinamicSiniestroDto;
import com.rocio.app.model.dto.PaginaDinamicSiniestroDto;
import com.rocio.app.repository.DinamicSiniestroRepository;
import org.springframework.stereotype.Service;

@Service
public class DinamicSiniestroService {

    private final DinamicSiniestroRepository repository;

    public DinamicSiniestroService(DinamicSiniestroRepository repository) {
        this.repository = repository;
    }

    public FiltrosDinamicSiniestroDto obtenerFiltros() {
        return repository.obtenerFiltros();
    }

    public PaginaDinamicSiniestroDto buscar(
            String gtlOp, String gtlStro, String anoMes, String gtl1Op,
            int page, int size) {

        long total   = repository.contar(gtlOp, gtlStro, anoMes, gtl1Op);
        var  content = repository.buscar(gtlOp, gtlStro, anoMes, gtl1Op, page, size);
        long pages   = size > 0 ? (long) Math.ceil((double) total / size) : 0L;

        return PaginaDinamicSiniestroDto.builder()
                .content(content)
                .totalElements(total)
                .page(page)
                .size(size)
                .totalPages(pages)
                .build();
    }
}
