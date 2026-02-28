package com.rocio.app.controller;

import com.rocio.app.model.dto.FiltrosDinamicSiniestroDto;
import com.rocio.app.model.dto.PaginaDinamicSiniestroDto;
import com.rocio.app.service.DinamicSiniestroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para la vista "Dinamic facturado por siniestro".
 *
 * GET /api/dinamic-siniestro/filtros → combos GTL_OP, GTL_STRO, AÑO_MES, GTL_1OP
 * GET /api/dinamic-siniestro         → tabla paginada: refstro | SUM(FACTURACION) | COUNT(n) | SUM(n)
 */
@RestController
@RequestMapping("/api/dinamic-siniestro")
public class DinamicSiniestroController {

    private final DinamicSiniestroService service;

    public DinamicSiniestroController(DinamicSiniestroService service) {
        this.service = service;
    }

    @GetMapping("/filtros")
    public ResponseEntity<FiltrosDinamicSiniestroDto> filtros() {
        return ResponseEntity.ok(service.obtenerFiltros());
    }

    @GetMapping
    public ResponseEntity<PaginaDinamicSiniestroDto> dinamic(
            @RequestParam(required = false) String gtlOp,
            @RequestParam(required = false) String gtlStro,
            @RequestParam(required = false) String anoMes,
            @RequestParam(required = false) String gtl1Op,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {

        return ResponseEntity.ok(service.buscar(gtlOp, gtlStro, anoMes, gtl1Op, page, size));
    }
}
