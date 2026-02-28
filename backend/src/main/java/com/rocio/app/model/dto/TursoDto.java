package com.rocio.app.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTOs para comunicación con la API HTTP de Turso (LibSQL).
 * Endpoint: POST /v2/pipeline
 */
public class TursoDto {

    // ─── REQUEST ────────────────────────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PipelineRequest {
        private List<Request> requests;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Request {
        private String type;  // "execute" | "close"
        private Statement stmt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Statement {
        private String sql;
        private List<Arg> args;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Arg {
        private String type;   // "integer" | "text" | "float" | "null"
        private String value;
    }

    // ─── RESPONSE ───────────────────────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PipelineResponse {
        private String baton;
        @JsonProperty("base_url")
        private String baseUrl;
        private List<PipelineResult> results;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PipelineResult {
        private String type;  // "ok" | "error"
        private ExecuteResponse response;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ExecuteResponse {
        private String type;
        private ExecuteResult result;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ExecuteResult {
        private List<Column> cols;
        private List<List<Value>> rows;
        @JsonProperty("affected_row_count")
        private Integer affectedRowCount;
        @JsonProperty("last_insert_rowid")
        private String lastInsertRowid;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Column {
        private String name;
        private String decltype;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Value {
        private String type;
        private String value;
    }
}
