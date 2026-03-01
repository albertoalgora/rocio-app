package com.rocio.app.controller;

import com.rocio.app.model.dto.FiltrosCruceDto;
import com.rocio.app.model.dto.PaginaCruceDto;
import com.rocio.app.service.CruceOpeFinalizadoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/datos-perse")
public class CruceOpeFinalizadoController {

    private final CruceOpeFinalizadoService service;

    public CruceOpeFinalizadoController(CruceOpeFinalizadoService service) {
        this.service = service;
    }

    /**
     * GET /api/cruce/filtros
     * Devuelve los valores distintos para los combos de la vista.
     */
    @GetMapping("/filtros")
    public ResponseEntity<FiltrosCruceDto> filtros() {
        return ResponseEntity.ok(service.obtenerFiltros());
    }

    /**
     * GET /api/cruce?gtlOp=&anoMes=&tipoEmisor=&tipoUsufin=&page=0&size=50
     * Devuelve las filas del cruce paginadas con columnas calculadas.
     */
    @GetMapping
    public ResponseEntity<PaginaCruceDto> cruce(
            @RequestParam(required = false) String gtlOp,
            @RequestParam(required = false) String anoMes,
            @RequestParam(required = false) String tipoEmisor,
            @RequestParam(required = false) String tipoUsufin,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {

        return ResponseEntity.ok(service.buscarCruce(gtlOp, anoMes, tipoEmisor, tipoUsufin, page, size));
    }
}
