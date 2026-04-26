import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ReporteResponse } from '../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class ReportesApiService {
  private readonly http = inject(HttpClient);
  private readonly resourceUrl = `${environment.apiBaseUrl}/reportes`;

  generar(clienteId: number, desde: string, hasta: string): Observable<ReporteResponse> {
    return this.http.get<ReporteResponse>(this.resourceUrl, {
      params: {
        clienteId,
        desde,
        hasta
      }
    });
  }
}
