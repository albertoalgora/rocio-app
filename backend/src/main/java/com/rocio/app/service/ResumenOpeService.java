package com.rocio.app.service;

import com.rocio.app.model.dto.FiltrosCruceDto;
import com.rocio.app.model.dto.ResumenOpeDto;
import com.rocio.app.repository.ResumenOpeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumenOpeService {

    private final ResumenOpeRepository repository;

    public ResumenOpeService(ResumenOpeRepository repository) {
        this.repository = repository;
    }

    public FiltrosCruceDto obtenerFiltros() {
        return repository.obtenerFiltros();
    }

    public List<ResumenOpeDto> buscar(
            String gtlOp, String anoMes, String tipoEmisor, String tipoUsufin) {
        return repository.buscar(gtlOp, anoMes, tipoEmisor, tipoUsufin);
    }
}
