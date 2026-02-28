export interface CruceItem {
  refstro:              string;
  gtlOp:                string;
  fecha:                string;
  anoApertura:          number;
  cantidadOperaciones:  number;   // COUNTIF Excel
  sumaFacturacion:      number;   // VLOOKUP → Resumen facturado (SUM FACTURACION por expediente)
  numeroOperacion:      number;   // VLOOKUP col N → campo n
  anoFechaOperacion:    number;   // YEAR(FECHA)
}

export interface FiltrosCruce {
  gtlOp:      string[];
  anoMes:     string[];
  tipoEmisor: string[];
  tipoUsufin: string[];
}

export interface PaginaCruce {
  content:       CruceItem[];
  totalElements: number;
  page:          number;
  size:          number;
  totalPages:    number;
}

export interface FiltrosCruceActivos {
  gtlOp?:      string;
  anoMes?:     string;
  tipoEmisor?: string;
  tipoUsufin?: string;
}
