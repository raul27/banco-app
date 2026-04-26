import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cuenta, CuentaPatchPayload, CuentaPayload } from '../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class CuentasApiService {
  private readonly http = inject(HttpClient);
  private readonly resourceUrl = `${environment.apiBaseUrl}/cuentas`;

  listar(): Observable<Cuenta[]> {
    return this.http.get<Cuenta[]>(this.resourceUrl);
  }

  crear(payload: CuentaPayload): Observable<Cuenta> {
    return this.http.post<Cuenta>(this.resourceUrl, payload);
  }

  actualizar(numeroCuenta: string, payload: CuentaPayload): Observable<Cuenta> {
    return this.http.put<Cuenta>(`${this.resourceUrl}/${numeroCuenta}`, payload);
  }

  actualizarParcial(numeroCuenta: string, payload: CuentaPatchPayload): Observable<Cuenta> {
    return this.http.patch<Cuenta>(`${this.resourceUrl}/${numeroCuenta}`, payload);
  }

  eliminar(numeroCuenta: string): Observable<void> {
    return this.http.delete<void>(`${this.resourceUrl}/${numeroCuenta}`);
  }
}
