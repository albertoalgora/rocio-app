package com.rocio.app.controller;

import com.rocio.app.model.dto.FiltrosResumenSiniestroDto;
import com.rocio.app.model.dto.PaginaResumenSiniestroDto;
import com.rocio.app.service.ResumenSiniestroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para la vista "Resumen facturado por siniestro".
 *
 * GET /api/resumen-siniestro/filtros → combos GTL_OP, GTL_1OP, AÑO_MES, GTL
 * GET /api/resumen-siniestro         → tabla paginada: refstro | SUM(FACTURACION)
 */
@RestController
@RequestMapping("/api/resumen-siniestro")
public class ResumenSiniestroController {

    private final ResumenSiniestroService service;

    public ResumenSiniestroController(ResumenSiniestroService service) {
        this.service = service;
    }

    @GetMapping("/filtros")
    public ResponseEntity<FiltrosResumenSiniestroDto> filtros() {
        return ResponseEntity.ok(service.obtenerFiltros());
    }

    @GetMapping
    public ResponseEntity<PaginaResumenSiniestroDto> resumen(
            @RequestParam(required = false) String gtlOp,
            @RequestParam(required = false) String gtl1Op,
            @RequestParam(required = false) String anoMes,
            @RequestParam(required = false) String gtl,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {

        return ResponseEntity.ok(service.buscar(gtlOp, gtl1Op, anoMes, gtl, page, size));
    }
}
