package com.rocio.app.model.dto;

/**
 * DTO para estadísticas de siniestros por mes.
 */
public class EstadisticaMesDto {

    private String anoMes;
    private Long   total;

    public EstadisticaMesDto() {}

    public EstadisticaMesDto(String anoMes, Long total) {
        this.anoMes = anoMes;
        this.total  = total;
    }

    public String getAnoMes() { return anoMes; }
    public void   setAnoMes(String anoMes) { this.anoMes = anoMes; }
    public Long   getTotal()  { return total; }
    public void   setTotal(Long total)     { this.total = total; }
}
