import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  FiltrosResumenOpe,
  FiltrosResumenOpeActivos,
  ResumenOpeItem
} from '../models/resumen-ope.model';

@Injectable({ providedIn: 'root' })
export class ResumenOpeService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/resumen-ope`;

  obtenerFiltros(): Observable<FiltrosResumenOpe> {
    return this.http.get<FiltrosResumenOpe>(`${this.base}/filtros`);
  }

  buscar(filtros: FiltrosResumenOpeActivos): Observable<ResumenOpeItem[]> {
    let params = new HttpParams();
    if (filtros.gtlOp)      params = params.set('gtlOp',      filtros.gtlOp);
    if (filtros.anoMes)     params = params.set('anoMes',     filtros.anoMes);
    if (filtros.tipoEmisor) params = params.set('tipoEmisor', filtros.tipoEmisor);
    if (filtros.tipoUsufin) params = params.set('tipoUsufin', filtros.tipoUsufin);
    return this.http.get<ResumenOpeItem[]>(this.base, { params });
  }
}
