import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Movimiento, MovimientoPayload } from '../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class MovimientosApiService {
  private readonly http = inject(HttpClient);
  private readonly resourceUrl = `${environment.apiBaseUrl}/movimientos`;

  listar(): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(this.resourceUrl);
  }

  crear(payload: MovimientoPayload): Observable<Movimiento> {
    return this.http.post<Movimiento>(this.resourceUrl, payload);
  }

  actualizar(id: number, payload: MovimientoPayload): Observable<Movimiento> {
    return this.http.put<Movimiento>(`${this.resourceUrl}/${id}`, payload);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.resourceUrl}/${id}`);
  }
}
