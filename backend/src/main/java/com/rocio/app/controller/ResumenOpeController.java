package com.rocio.app.controller;

import com.rocio.app.model.dto.FiltrosCruceDto;
import com.rocio.app.model.dto.ResumenOpeDto;
import com.rocio.app.service.ResumenOpeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para la vista "Resumen Facturado ope finalizado".
 *
 * GET /api/resumen-ope/filtros → combos GTL_OP, AÑO_MES, TIPO_EMISOR, TIPO_USUFIN
 * GET /api/resumen-ope         → lista agrupada por año (sin paginación)
 */
@RestController
@RequestMapping("/api/resumen-ope")
public class ResumenOpeController {

    private final ResumenOpeService service;

    public ResumenOpeController(ResumenOpeService service) {
        this.service = service;
    }

    @GetMapping("/filtros")
    public ResponseEntity<FiltrosCruceDto> filtros() {
        return ResponseEntity.ok(service.obtenerFiltros());
    }

    @GetMapping
    public ResponseEntity<List<ResumenOpeDto>> resumen(
            @RequestParam(required = false) String gtlOp,
            @RequestParam(required = false) String anoMes,
            @RequestParam(required = false) String tipoEmisor,
            @RequestParam(required = false) String tipoUsufin) {

        return ResponseEntity.ok(service.buscar(gtlOp, anoMes, tipoEmisor, tipoUsufin));
    }
}
