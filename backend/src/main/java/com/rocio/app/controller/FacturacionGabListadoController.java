package com.rocio.app.controller;

import com.rocio.app.model.dto.EstadisticaMesDto;
import com.rocio.app.service.FacturacionGabListadoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facturacion")
public class FacturacionGabListadoController {

    private final FacturacionGabListadoService service;

    public FacturacionGabListadoController(FacturacionGabListadoService service) {
        this.service = service;
    }

    /**
     * GET /api/facturacion/por-mes
     * Devuelve [{anoMes: "2024-1", total: 123}, ...]
     */
    @GetMapping("/por-mes")
    public ResponseEntity<List<EstadisticaMesDto>> estadisticasPorMes() {
        return ResponseEntity.ok(service.estadisticasPorMes());
    }
}
