import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { FiltrosCruce, FiltrosCruceActivos, PaginaCruce } from '../models/cruce.model';

@Injectable({ providedIn: 'root' })
export class CruceService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/datos-perse`;

  /** Valores disponibles para los combos de filtro */
  obtenerFiltros(): Observable<FiltrosCruce> {
    return this.http.get<FiltrosCruce>(`${this.base}/filtros`);
  }

  /** Lista paginada del cruce con filtros activos */
  buscarCruce(filtros: FiltrosCruceActivos, page: number, size: number): Observable<PaginaCruce> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (filtros.gtlOp)      params = params.set('gtlOp',      filtros.gtlOp);
    if (filtros.anoMes)     params = params.set('anoMes',     filtros.anoMes);
    if (filtros.tipoEmisor) params = params.set('tipoEmisor', filtros.tipoEmisor);
    if (filtros.tipoUsufin) params = params.set('tipoUsufin', filtros.tipoUsufin);

    return this.http.get<PaginaCruce>(this.base, { params });
  }
}
