import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface EstadisticaMes {
  anoMes: string;
  total:  number;
}

@Injectable({ providedIn: 'root' })
export class FacturacionService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/facturacion`;

  estadisticasPorMes(): Observable<EstadisticaMes[]> {
    return this.http.get<EstadisticaMes[]>(`${this.base}/por-mes`);
  }
}
