/** Ítem de la tabla "Resumen Facturado ope finalizado" — agrupado por AÑO APERTURA */
export interface ResumenOpeItem {
  anoApertura:      number | null;
  totalOperaciones: number | null;
  sumaFacturacion:  number | null;
}

/** Filtros compartidos con la vista Cruce (misma fuente de datos) */
export interface FiltrosResumenOpe {
  gtlOp:       string[];
  anoMes:      string[];
  tipoEmisor:  string[];
  tipoUsufin:  string[];
}

/** Filtros activos seleccionados por el usuario */
export interface FiltrosResumenOpeActivos {
  gtlOp?:      string;
  anoMes?:     string;
  tipoEmisor?: string;
  tipoUsufin?: string;
}
