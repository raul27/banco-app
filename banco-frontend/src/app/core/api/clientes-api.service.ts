import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cliente, ClientePatchPayload, ClientePayload } from '../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class ClientesApiService {
  private readonly http = inject(HttpClient);
  private readonly resourceUrl = `${environment.apiBaseUrl}/clientes`;

  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.resourceUrl);
  }

  crear(payload: ClientePayload): Observable<Cliente> {
    return this.http.post<Cliente>(this.resourceUrl, payload);
  }

  actualizar(id: number, payload: ClientePayload): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.resourceUrl}/${id}`, payload);
  }

  actualizarParcial(id: number, payload: ClientePatchPayload): Observable<Cliente> {
    return this.http.patch<Cliente>(`${this.resourceUrl}/${id}`, payload);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.resourceUrl}/${id}`);
  }
}
