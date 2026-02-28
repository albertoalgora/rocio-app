package com.rocio.app.repository;

import com.rocio.app.model.dto.EstadisticaMesDto;
import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class FacturacionGabListadoRepository {

    private final TursoClient tursoClient;

    public FacturacionGabListadoRepository(TursoClient tursoClient) {
        this.tursoClient = tursoClient;
    }

    /**
     * Devuelve el conteo de refstro agrupado por anoMes,
     * ordenado cronológicamente (año ASC, mes ASC).
     */
    public List<EstadisticaMesDto> contarPorMes() {
        String sql = """
                SELECT ANO_MES, COUNT(refstro) AS total
                FROM FacturacionGabListado
                GROUP BY ANO_MES
                ORDER BY
                    CAST(SUBSTR(ANO_MES, 1, INSTR(ANO_MES,'-')-1) AS INTEGER),
                    CAST(SUBSTR(ANO_MES, INSTR(ANO_MES,'-')+1)     AS INTEGER)
                """;

        TursoDto.ExecuteResult result = tursoClient.firstResult(tursoClient.execute(sql));

        List<EstadisticaMesDto> lista = new ArrayList<>();
        if (result.getRows() == null) return lista;

        List<String> cols = result.getCols().stream()
                .map(TursoDto.Column::getName)
                .toList();

        for (var row : result.getRows()) {
            EstadisticaMesDto dto = new EstadisticaMesDto();
            for (int i = 0; i < cols.size(); i++) {
                String val = row.get(i).getValue();
                switch (cols.get(i)) {
                    case "ANO_MES" -> dto.setAnoMes(val);
                    case "total"   -> dto.setTotal(val != null ? Long.parseLong(val) : 0L);
                }
            }
            lista.add(dto);
        }
        return lista;
    }
}
