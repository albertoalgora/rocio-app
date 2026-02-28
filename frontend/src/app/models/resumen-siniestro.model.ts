/** Ítem de la tabla "Resumen facturado por siniestro" — agrupado por refstro */
export interface ResumenSiniestroItem {
  refExpediente:  string | null;
  sumaFacturacion: number | null;
}

/** Filtros disponibles para la vista */
export interface FiltrosResumenSiniestro {
  gtlOp:  string[];
  gtl1Op: string[];
  anoMes: string[];
  gtl:    string[];
}

/** Filtros activos seleccionados por el usuario */
export interface FiltrosResumenSiniestroActivos {
  gtlOp?:  string;
  gtl1Op?: string;
  anoMes?: string;
  gtl?:    string;
}

/** Respuesta paginada del backend */
export interface PaginaResumenSiniestro {
  content:       ResumenSiniestroItem[];
  totalElements: number;
  page:          number;
  size:          number;
  totalPages:    number;
}
