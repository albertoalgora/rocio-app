import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  FiltrosDinamicSiniestro,
  FiltrosDinamicSiniestroActivos,
  PaginaDinamicSiniestro
} from '../models/dinamic-siniestro.model';

@Injectable({ providedIn: 'root' })
export class DinamicSiniestroService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/dinamic-siniestro`;

  obtenerFiltros(): Observable<FiltrosDinamicSiniestro> {
    return this.http.get<FiltrosDinamicSiniestro>(`${this.base}/filtros`);
  }

  buscar(
    filtros: FiltrosDinamicSiniestroActivos,
    page: number,
    size: number
  ): Observable<PaginaDinamicSiniestro> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);
    if (filtros.gtlOp)   params = params.set('gtlOp',   filtros.gtlOp);
    if (filtros.gtlStro) params = params.set('gtlStro', filtros.gtlStro);
    if (filtros.anoMes)  params = params.set('anoMes',  filtros.anoMes);
    if (filtros.gtl1Op)  params = params.set('gtl1Op',  filtros.gtl1Op);
    return this.http.get<PaginaDinamicSiniestro>(this.base, { params });
  }
}
