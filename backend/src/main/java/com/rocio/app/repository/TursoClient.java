package com.rocio.app.repository;

import com.rocio.app.model.dto.TursoDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Cliente HTTP genérico para ejecutar sentencias SQL en Turso.
 * Toda operación pasa por el endpoint /v2/pipeline de LibSQL.
 */
@Component
public class TursoClient {

    private final RestClient restClient;

    public TursoClient(RestClient tursoRestClient) {
        this.restClient = tursoRestClient;
    }

    /**
     * Ejecuta una sentencia SQL y retorna el resultado completo de la pipeline.
     */
    public TursoDto.PipelineResponse execute(String sql, List<TursoDto.Arg> args) {
        var request = TursoDto.PipelineRequest.builder()
                .requests(List.of(
                        TursoDto.Request.builder()
                                .type("execute")
                                .stmt(TursoDto.Statement.builder()
                                        .sql(sql)
                                        .args(args != null ? args : List.of())
                                        .build())
                                .build(),
                        TursoDto.Request.builder()
                                .type("close")
                                .build()
                ))
                .build();

        return restClient.post()
                .uri("/v2/pipeline")
                .body(request)
                .retrieve()
                .body(TursoDto.PipelineResponse.class);
    }

    /** Shortcut sin parametros. */
    public TursoDto.PipelineResponse execute(String sql) {
        return execute(sql, List.of());
    }

    /** Obtiene el ExecuteResult del primer resultado de la pipeline. */
    public TursoDto.ExecuteResult firstResult(TursoDto.PipelineResponse response) {
        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            throw new RuntimeException("Turso: respuesta vacía");
        }
        var first = response.getResults().get(0);
        if (!"ok".equals(first.getType())) {
            throw new RuntimeException("Turso: error en la consulta SQL");
        }
        return first.getResponse().getResult();
    }
}
