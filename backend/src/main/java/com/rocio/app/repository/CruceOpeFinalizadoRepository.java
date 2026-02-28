package com.rocio.app.repository;

import com.rocio.app.model.dto.CruceOpeFinalizadoDto;
import com.rocio.app.model.dto.FiltrosCruceDto;
import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para la vista "Cruce con fichero ope finalizad".
 *
 * Traduce las fórmulas Excel a SQL sobre FACTURACION_GAB_LISTADO:
 *   E (COUNTIF)             → COUNT(*) OVER (PARTITION BY refstro)
 *   F (VLOOKUP → Resumen)   → SUM(FACTURACION) OVER (PARTITION BY refstro)
 *   G (VLOOKUP col N)       → campo n
 *   H (YEAR)                → CAST(SUBSTR(FALTAOP, 1, 4) AS INTEGER)
 */
@Repository
public class CruceOpeFinalizadoRepository {

    private final TursoClient tursoClient;

    public CruceOpeFinalizadoRepository(TursoClient tursoClient) {
        this.tursoClient = tursoClient;
    }

    // ─── Filtros para los combos ────────────────────────────────────────────────

    /**
     * Devuelve los valores distintos de cada campo de filtro.
     * Se hacen 4 llamadas separadas a Turso.
     */
    public FiltrosCruceDto obtenerFiltros() {
        return FiltrosCruceDto.builder()
                .gtlOp(queryDistinct(
                        "SELECT DISTINCT GTL_OP FROM FacturacionGabListado WHERE GTL_OP IS NOT NULL ORDER BY GTL_OP"))
                .anoMes(queryDistinct(
                        """
                        SELECT DISTINCT ANO_MES FROM FacturacionGabListado
                        WHERE ANO_MES IS NOT NULL
                        ORDER BY
                            CAST(SUBSTR(ANO_MES, 1, INSTR(ANO_MES,'-')-1) AS INTEGER),
                            CAST(SUBSTR(ANO_MES, INSTR(ANO_MES,'-')+1)    AS INTEGER)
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

    // ─── Cuenta total con filtros (para el paginador) ───────────────────────────

    public long contarCruce(String gtlOp, String anoMes, String tipoEmisor, String tipoUsufin) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM FacturacionGabListado WHERE 1=1");
        List<TursoDto.Arg> args = buildArgs(sql, gtlOp, anoMes, tipoEmisor, tipoUsufin);

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));
        if (result.getRows() == null || result.getRows().isEmpty()) return 0L;
        String val = result.getRows().get(0).get(0).getValue();
        return val != null ? Long.parseLong(val) : 0L;
    }

    // ─── Consulta paginada del cruce ────────────────────────────────────────────

    /**
     * Devuelve las filas del cruce con columnas calculadas equivalentes a Excel:
     *   cantidadOperaciones = COUNT(*)  OVER (PARTITION BY refstro)
     *   sumaFacturacion     = SUM(FACTURACION) OVER (PARTITION BY refstro)
     *   numeroOperacion     = n
     *   anoFechaOperacion   = YEAR(FALTAOP)
     */
    public List<CruceOpeFinalizadoDto> buscarCruce(
            String gtlOp, String anoMes, String tipoEmisor, String tipoUsufin,
            int page, int size) {

        StringBuilder sql = new StringBuilder("""
                SELECT
                    refstro,
                    GTL_OP  AS gtlOp,
                    FALTAOP AS fecha,
                    CAST(SUBSTR(FALTAOP, 1, 4) AS INTEGER)          AS anoApertura,
                    COUNT(*) OVER (PARTITION BY refstro)             AS cantidadOperaciones,
                    SUM(FACTURACION) OVER (PARTITION BY refstro)     AS sumaFacturacion,
                    CAST(n AS INTEGER)                               AS numeroOperacion,
                    CAST(SUBSTR(FALTAOP, 1, 4) AS INTEGER)          AS anoFechaOperacion
                FROM FacturacionGabListado
                WHERE 1=1
                """);

        List<TursoDto.Arg> args = buildArgs(sql, gtlOp, anoMes, tipoEmisor, tipoUsufin);

        sql.append(" ORDER BY refstro, CAST(n AS INTEGER)");
        sql.append(" LIMIT ? OFFSET ?");
        args.add(TursoDto.Arg.builder().type("integer").value(String.valueOf(size)).build());
        args.add(TursoDto.Arg.builder().type("integer").value(String.valueOf((long) page * size)).build());

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql.toString(), args));

        List<CruceOpeFinalizadoDto> lista = new ArrayList<>();
        if (result.getRows() == null) return lista;

        List<String> cols = result.getCols().stream()
                .map(TursoDto.Column::getName)
                .toList();

        for (var row : result.getRows()) {
            CruceOpeFinalizadoDto dto = new CruceOpeFinalizadoDto();
            for (int i = 0; i < cols.size(); i++) {
                String val = row.get(i).getValue();
                switch (cols.get(i)) {
                    case "refstro"              -> dto.setRefstro(val);
                    case "gtlOp"                -> dto.setGtlOp(val);
                    case "fecha"                -> dto.setFecha(val != null && val.length() >= 10 ? val.substring(0, 10) : val);
                    case "anoApertura"          -> dto.setAnoApertura(parseIntSafe(val));
                    case "cantidadOperaciones"  -> dto.setCantidadOperaciones(parseLongSafe(val));
                    case "sumaFacturacion"      -> dto.setSumaFacturacion(parseLongSafe(val));
                    case "numeroOperacion"      -> dto.setNumeroOperacion(parseIntSafe(val));
                    case "anoFechaOperacion"    -> dto.setAnoFechaOperacion(parseIntSafe(val));
                }
            }
            lista.add(dto);
        }
        return lista;
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    /**
     * Añade las cláusulas WHERE dinámicas al StringBuilder y devuelve la lista de args.
     */
    private List<TursoDto.Arg> buildArgs(
            StringBuilder sql, String gtlOp, String anoMes, String tipoEmisor, String tipoUsufin) {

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
        return args;
    }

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
