package com.rocio.app.service;

import com.rocio.app.model.dto.EstadisticaMesDto;
import com.rocio.app.repository.FacturacionGabListadoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacturacionGabListadoService {

    private final FacturacionGabListadoRepository repository;

    public FacturacionGabListadoService(FacturacionGabListadoRepository repository) {
        this.repository = repository;
    }

    public List<EstadisticaMesDto> estadisticasPorMes() {
        return repository.contarPorMes();
    }
}
