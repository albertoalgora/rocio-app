export interface CruceItem {
  refstro:     string;
  gtlOp:       string;
  fecha:       string;
  anoApertura: number;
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
