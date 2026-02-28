/** Ítem de la tabla "Dinamic facturado por siniestro" — agrupado por refstro */
export interface DinamicSiniestroItem {
  refExpediente:  string | null;
  sumaFacturacion: number | null;
  cuentaN:         number | null;
  sumaN:           number | null;
}

/** Filtros disponibles para la vista */
export interface FiltrosDinamicSiniestro {
  gtlOp:   string[];
  gtlStro: string[];
  anoMes:  string[];
  gtl1Op:  string[];
}

/** Filtros activos seleccionados por el usuario */
export interface FiltrosDinamicSiniestroActivos {
  gtlOp?:   string;
  gtlStro?: string;
  anoMes?:  string;
  gtl1Op?:  string;
}

/** Respuesta paginada del backend */
export interface PaginaDinamicSiniestro {
  content:       DinamicSiniestroItem[];
  totalElements: number;
  page:          number;
  size:          number;
  totalPages:    number;
}
