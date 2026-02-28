package com.rocio.app.repository;

import com.rocio.app.model.dto.DinamicFacturadoSiniestroDto;
import com.rocio.app.model.dto.FiltrosDinamicSiniestroDto;
import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para la vista "Dinamic facturado por siniestro".
 *
 * Consolida las múltiples tablas dinámicas de esa hoja Excel en una sola consulta:
 *   refstro          → REF EXPEDIENTE (clave de siniestro)
 *   sumaFacturacion  → SUM(FACTURACION)
 *   cuentaN          → COUNT(n)     equivale a "Cuenta de n"
 *   sumaN            → SUM(n)       equivale a "Suma de n"
 *
 * Filtros disponibles: GTL_OP, GTL_STRO, AÑO_MES, GTL_1OP
 */
@Repository
public class DinamicSiniestroRepository {

    private final TursoClient tursoClient;

    public DinamicSiniestroRepository(TursoClient tursoClient) {
        this.tursoClient = tursoClient;
    }

    // ─── Filtros para los combos ────────────────────────────────────────────────

    public FiltrosDinamicSiniestroDto obtenerFiltros() {
        return FiltrosDinamicSiniestroDto.builder()
                .gtlOp(queryDistinct(
                        "SELECT DISTINCT GTL_OP FROM FacturacionGabListado WHERE GTL_OP IS NOT NULL ORDER BY GTL_OP"))
                .gtlStro(queryDistinct(
                        "SELECT DISTINCT GTL_STRO FROM FacturacionGabListado WHERE GTL_STRO IS NOT NULL ORDER BY GTL_STRO"))
                .anoMes(queryDistinct(
                        """
                        SELECT DISTINCT ANO_MES FROM FacturacionGabListado
                        WHERE ANO_MES IS NOT NULL
                        ORDER BY CAST(SUBSTR(ANO_MES,1,INSTR(ANO_MES,'-')-1) AS INTEGER),
                                 CAST(SUBSTR(ANO_MES,INSTR(ANO_MES,'-')+1)    AS INTEGER)
                        """))
                .gtl1Op(queryDistinct(
                        "SELECT DISTINCT GTL_1OP FROM FacturacionGabListado WHERE GTL_1OP IS NOT NULL ORDER BY GTL_1OP"))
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

    // ─── Cuenta total ───────────────────────────────────────────────────────────

    public long contar(String gtlOp, String gtlStro, String anoMes, String gtl1Op) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(DISTINCT refstro) FROM FacturacionGabListado WHERE 1=1");
        List<TursoDto.Arg> args = buildArgs(sql, gtlOp, gtlStro, anoMes, gtl1Op);

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));
        if (result.getRows() == null || result.getRows().isEmpty()) return 0L;
        String val = result.getRows().get(0).get(0).getValue();
        return val != null ? Long.parseLong(val) : 0L;
    }

    // ─── Consulta paginada ──────────────────────────────────────────────────────

    public List<DinamicFacturadoSiniestroDto> buscar(
            String gtlOp, String gtlStro, String anoMes, String gtl1Op,
            int page, int size) {

        StringBuilder sql = new StringBuilder("""
                SELECT refstro,
                       SUM(FACTURACION)        AS sumaFacturacion,
                       COUNT(n)                AS cuentaN,
                       SUM(CAST(n AS REAL))    AS sumaN
                FROM FacturacionGabListado
                WHERE 1=1
                """);

        List<TursoDto.Arg> args = buildArgs(sql, gtlOp, gtlStro, anoMes, gtl1Op);
        sql.append(" GROUP BY refstro ORDER BY refstro LIMIT ? OFFSET ?");
        args.add(TursoDto.Arg.builder().type("integer").value(String.valueOf(size)).build());
        args.add(TursoDto.Arg.builder().type("integer").value(String.valueOf((long) page * size)).build());

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));

        List<DinamicFacturadoSiniestroDto> lista = new ArrayList<>();
        if (result.getRows() == null) return lista;

        List<String> cols = result.getCols().stream()
                .map(TursoDto.Column::getName)
                .toList();

        for (var row : result.getRows()) {
            DinamicFacturadoSiniestroDto dto = new DinamicFacturadoSiniestroDto();
            for (int i = 0; i < cols.size(); i++) {
                String val = row.get(i).getValue();
                switch (cols.get(i)) {
                    case "refstro"         -> dto.setRefExpediente(val);
                    case "sumaFacturacion" -> dto.setSumaFacturacion(parseDoubleSafe(val));
                    case "cuentaN"         -> dto.setCuentaN(parseLongSafe(val));
                    case "sumaN"           -> dto.setSumaN(parseDoubleSafe(val));
                }
            }
            lista.add(dto);
        }
        return lista;
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private List<TursoDto.Arg> buildArgs(
            StringBuilder sql, String gtlOp, String gtlStro, String anoMes, String gtl1Op) {

        List<TursoDto.Arg> args = new ArrayList<>();

        if (gtlOp  != null && !gtlOp.isBlank())  {
            sql.append(" AND GTL_OP = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtlOp).build());
        }
        if (gtlStro != null && !gtlStro.isBlank()) {
            sql.append(" AND GTL_STRO = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtlStro).build());
        }
        if (anoMes != null && !anoMes.isBlank()) {
            sql.append(" AND ANO_MES = ?");
            args.add(TursoDto.Arg.builder().type("text").value(anoMes).build());
        }
        if (gtl1Op != null && !gtl1Op.isBlank()) {
            sql.append(" AND GTL_1OP = ?");
            args.add(TursoDto.Arg.builder().type("text").value(gtl1Op).build());
        }
        return args;
    }

    private Double parseDoubleSafe(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Double.parseDouble(val); }
        catch (NumberFormatException e) { return null; }
    }

    private Long parseLongSafe(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Long.parseLong(val.contains(".") ? val.substring(0, val.indexOf('.')) : val); }
        catch (NumberFormatException e) { return null; }
    }
}
