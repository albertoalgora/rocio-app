package com.rocio.app.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacturacionGabListado {

    private String refstro;         // TEXT — referencia expediente
    private String codop;           // TEXT — código operación
    private String faltaop;         // TEXT — fecha alta operación (ISO: YYYY-MM-DD)
    private String fterm;           // TEXT — fecha término
    private String gtlOp;           // TEXT — GTL operación
    private String anoMes;          // TEXT — año-mes (ej: '2024-1')
    private String tipoEmisor;      // TEXT — 'AZ', 'GAB'...
    private String tipoUsufin;      // TEXT
    private String reasignada;      // TEXT — nullable
    private String fechprot;        // TEXT — fecha protocolo
    private String fechacierreg;    // TEXT — fecha cierre registro (nullable)
    private Integer gtl;            // INTEGER
    private String gtlStro;         // TEXT
    private Integer n;              // INTEGER — contador operación
    private String gtl1op;          // TEXT — nullable
    private Integer facturacion;    // INTEGER
    private String fenextrCod;      // TEXT — nullable
    private String usufin;          // TEXT — nullable
    private Integer nTpa;           // INTEGER — nullable
    private String modelotc;        // TEXT — nullable
}
