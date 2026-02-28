import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  FiltrosResumenSiniestro,
  FiltrosResumenSiniestroActivos,
  PaginaResumenSiniestro
} from '../models/resumen-siniestro.model';

@Injectable({ providedIn: 'root' })
export class ResumenSiniestroService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/resumen-siniestro`;

  obtenerFiltros(): Observable<FiltrosResumenSiniestro> {
    return this.http.get<FiltrosResumenSiniestro>(`${this.base}/filtros`);
  }

  buscar(
    filtros: FiltrosResumenSiniestroActivos,
    page: number,
    size: number
  ): Observable<PaginaResumenSiniestro> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);
    if (filtros.gtlOp)  params = params.set('gtlOp',  filtros.gtlOp);
    if (filtros.gtl1Op) params = params.set('gtl1Op', filtros.gtl1Op);
    if (filtros.anoMes) params = params.set('anoMes', filtros.anoMes);
    if (filtros.gtl)    params = params.set('gtl',    filtros.gtl);
    return this.http.get<PaginaResumenSiniestro>(this.base, { params });
  }
}
