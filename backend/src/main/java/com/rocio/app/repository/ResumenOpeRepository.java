package com.rocio.app.repository;

import com.rocio.app.model.dto.FiltrosCruceDto;
import com.rocio.app.model.dto.ResumenOpeDto;
import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para la vista "Resumen Facturado ope finalizado"
 * (equivalente a la hoja "Análisis cruce fichero Alex" del Excel).
 *
 * Agrega FACTURACION_GAB_LISTADO por año de apertura mostrando:
 *   AÑO APERTURA     → CAST(SUBSTR(FALTAOP,1,4) AS INTEGER)
 *   totalOperaciones → COUNT(*)  agrupado por año
 *   sumaFacturacion  → SUM(FACTURACION) agrupado por año
 *
 * Filtros disponibles: GTL_OP, AÑO_MES, TIPO_EMISOR, TIPO_USUFIN
 * No necesita paginación: pocos años distintos (≤ 10 filas típicamente).
 */
@Repository
public class ResumenOpeRepository {

    private final TursoClient tursoClient;

    public ResumenOpeRepository(TursoClient tursoClient) {
        this.tursoClient = tursoClient;
    }

    // ─── Filtros para los combos ────────────────────────────────────────────────

    /** Reutiliza los mismos combos que la vista Cruce (mismo origen de datos). */
    public FiltrosCruceDto obtenerFiltros() {
        return FiltrosCruceDto.builder()
                .gtlOp(queryDistinct(
                        "SELECT DISTINCT GTL_OP FROM FacturacionGabListado WHERE GTL_OP IS NOT NULL ORDER BY GTL_OP"))
                .anoMes(queryDistinct(
                        """
                        SELECT DISTINCT ANO_MES FROM FacturacionGabListado
                        WHERE ANO_MES IS NOT NULL
                        ORDER BY CAST(SUBSTR(ANO_MES,1,INSTR(ANO_MES,'-')-1) AS INTEGER),
                                 CAST(SUBSTR(ANO_MES,INSTR(ANO_MES,'-')+1)    AS INTEGER)
                        """))
                .tipoEmisor(queryDistinct(
                        "SELECT DISTINCT TIPO_EMISOR FROM FacturacionGabListado WHERE TIPO_EMISOR IS NOT NULL ORDER BY TIPO_EMISOR"))
                .tipoUsufin(queryDistinct(
                        "SELECT DISTINCT TIPO_USUFIN FROM FacturacionGabListado WHERE TIPO_USUFIN IS NOT NULL ORDER BY TIPO_USUFIN"))
                .build();
    }

    private List<String> queryDistinct(String sql) {
        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql));
        List<String> values = new ArrayList<>();
        if (result.getRows() == null) return values;
        for (var row : result.getRows()) {
            if (!row.isEmpty() && row.get(0).getValue() != null) {
                values.add(row.get(0).getValue());
            }
        }
        return values;
    }

    // ─── Consulta agrupada por año ──────────────────────────────────────────────

    public List<ResumenOpeDto> buscar(String gtlOp, String anoMes, String tipoEmisor, String tipoUsufin) {

        StringBuilder sql = new StringBuilder("""
                SELECT
                    CAST(SUBSTR(FALTAOP, 1, 4) AS INTEGER) AS anoApertura,
                    COUNT(*)                                AS totalOperaciones,
                    SUM(FACTURACION)                        AS sumaFacturacion
                FROM FacturacionGabListado
                WHERE FALTAOP IS NOT NULL AND FALTAOP != ''
                """);

        List<TursoDto.Arg> args = new ArrayList<>();

        if (gtlOp != null && !gtlOp.isBlank()) {
            sql.append(" AND GTL_OP = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtlOp).build());
        }
        if (anoMes != null && !anoMes.isBlank()) {
            sql.append(" AND ANO_MES = ?");
            args.add(TursoDto.Arg.builder().type("text").value(anoMes).build());
        }
        if (tipoEmisor != null && !tipoEmisor.isBlank()) {
            sql.append(" AND TIPO_EMISOR = ?");
            args.add(TursoDto.Arg.builder().type("text").value(tipoEmisor).build());
        }
        if (tipoUsufin != null && !tipoUsufin.isBlank()) {
            sql.append(" AND TIPO_USUFIN = ?");
            args.add(TursoDto.Arg.builder().type("text").value(tipoUsufin).build());
        }

        sql.append(" GROUP BY CAST(SUBSTR(FALTAOP, 1, 4) AS INTEGER) ORDER BY anoApertura");

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));

        List<ResumenOpeDto> lista = new ArrayList<>();
        if (result.getRows() == null) return lista;

        List<String> cols = result.getCols().stream()
                .map(TursoDto.Column::getName)
                .toList();

        for (var row : result.getRows()) {
            ResumenOpeDto dto = new ResumenOpeDto();
            for (int i = 0; i < cols.size(); i++) {
                String val = row.get(i).getValue();
                switch (cols.get(i)) {
                    case "anoApertura"      -> dto.setAnoApertura(parseIntSafe(val));
                    case "totalOperaciones" -> dto.setTotalOperaciones(parseLongSafe(val));
                    case "sumaFacturacion"  -> dto.setSumaFacturacion(parseLongSafe(val));
                }
            }
            lista.add(dto);
        }
        return lista;
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private Integer parseIntSafe(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Integer.parseInt(val.contains(".") ? val.substring(0, val.indexOf('.')) : val); }
        catch (NumberFormatException e) { return null; }
    }

    private Long parseLongSafe(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Long.parseLong(val.contains(".") ? val.substring(0, val.indexOf('.')) : val); }
        catch (NumberFormatException e) { return null; }
    }
}
