package com.rocio.app.repository;

import com.rocio.app.model.dto.FiltrosResumenSiniestroDto;
import com.rocio.app.model.dto.ResumenFacturadoSiniestroDto;
import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para la vista "Resumen facturado por siniestro".
 *
 * Tabla dinámica Excel equivalente — agrupa FACTURACION_GAB_LISTADO por refstro:
 *   Etiquetas de fila → refstro (REF EXPEDIENTE)
 *   Suma de FACTURACION → SUM(FACTURACION)
 *
 * Filtros disponibles: GTL_OP, GTL_1OP, AÑO_MES, GTL
 */
@Repository
public class ResumenSiniestroRepository {

    private final TursoClient tursoClient;

    public ResumenSiniestroRepository(TursoClient tursoClient) {
        this.tursoClient = tursoClient;
    }

    // ─── Filtros para los combos ────────────────────────────────────────────────

    public FiltrosResumenSiniestroDto obtenerFiltros() {
        return FiltrosResumenSiniestroDto.builder()
                .gtlOp(queryDistinct(
                        "SELECT DISTINCT GTL_OP FROM FacturacionGabListado WHERE GTL_OP IS NOT NULL ORDER BY GTL_OP"))
                .gtl1Op(queryDistinct(
                        "SELECT DISTINCT GTL_1OP FROM FacturacionGabListado WHERE GTL_1OP IS NOT NULL ORDER BY GTL_1OP"))
                .anoMes(queryDistinct(
                        """
                        SELECT DISTINCT ANO_MES FROM FacturacionGabListado
                        WHERE ANO_MES IS NOT NULL
                        ORDER BY CAST(SUBSTR(ANO_MES,1,INSTR(ANO_MES,'-')-1) AS INTEGER),
                                 CAST(SUBSTR(ANO_MES,INSTR(ANO_MES,'-')+1)    AS INTEGER)
                        """))
                .gtl(queryDistinct(
                        "SELECT DISTINCT CAST(GTL AS TEXT) FROM FacturacionGabListado WHERE GTL IS NOT NULL ORDER BY CAST(GTL AS INTEGER)"))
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

    // ─── Cuenta total de siniestros distintos ───────────────────────────────────

    public long contar(String gtlOp, String gtl1Op, String anoMes, String gtl) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(DISTINCT refstro) FROM FacturacionGabListado WHERE 1=1");
        List<TursoDto.Arg> args = buildArgs(sql, gtlOp, gtl1Op, anoMes, gtl);

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));
        if (result.getRows() == null || result.getRows().isEmpty()) return 0L;
        String val = result.getRows().get(0).get(0).getValue();
        return val != null ? Long.parseLong(val) : 0L;
    }

    // ─── Consulta paginada ──────────────────────────────────────────────────────

    public List<ResumenFacturadoSiniestroDto> buscar(
            String gtlOp, String gtl1Op, String anoMes, String gtl,
            int page, int size) {

        StringBuilder sql = new StringBuilder("""
                SELECT refstro,
                       SUM(FACTURACION) AS sumaFacturacion
                FROM FacturacionGabListado
                WHERE 1=1
                """);

        List<TursoDto.Arg> args = buildArgs(sql, gtlOp, gtl1Op, anoMes, gtl);
        sql.append(" GROUP BY refstro ORDER BY refstro LIMIT ? OFFSET ?");
        args.add(TursoDto.Arg.builder().type("integer").value(String.valueOf(size)).build());
        args.add(TursoDto.Arg.builder().type("integer").value(String.valueOf((long) page * size)).build());

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));

        List<ResumenFacturadoSiniestroDto> lista = new ArrayList<>();
        if (result.getRows() == null) return lista;

        List<String> cols = result.getCols().stream()
                .map(TursoDto.Column::getName)
                .toList();

        for (var row : result.getRows()) {
            ResumenFacturadoSiniestroDto dto = new ResumenFacturadoSiniestroDto();
            for (int i = 0; i < cols.size(); i++) {
                String val = row.get(i).getValue();
                switch (cols.get(i)) {
                    case "refstro"         -> dto.setRefExpediente(val);
                    case "sumaFacturacion" -> dto.setSumaFacturacion(parseLongSafe(val));
                }
            }
            lista.add(dto);
        }
        return lista;
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private List<TursoDto.Arg> buildArgs(
            StringBuilder sql, String gtlOp, String gtl1Op, String anoMes, String gtl) {

        List<TursoDto.Arg> args = new ArrayList<>();

        if (gtlOp  != null && !gtlOp.isBlank())  {
            sql.append(" AND GTL_OP = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtlOp).build());
        }
        if (gtl1Op != null && !gtl1Op.isBlank()) {
            sql.append(" AND GTL_1OP = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtl1Op).build());
        }
        if (anoMes != null && !anoMes.isBlank()) {
            sql.append(" AND ANO_MES = ?");
            args.add(TursoDto.Arg.builder().type("text").value(anoMes).build());
        }
        if (gtl != null && !gtl.isBlank()) {
            sql.append(" AND CAST(GTL AS TEXT) = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtl).build());
        }
        return args;
    }

    private Long parseLongSafe(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Long.parseLong(val.contains(".") ? val.substring(0, val.indexOf('.')) : val); }
        catch (NumberFormatException e) { return null; }
    }
}
