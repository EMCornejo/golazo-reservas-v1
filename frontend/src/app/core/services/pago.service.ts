import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { EstadoPago, Page, Pago, PagoRequest } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PagoService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  informar(reservaId: number, p: PagoRequest): Observable<Pago> { return this.http.post<Pago>(`${this.api}/reservas/${reservaId}/pagos`, p); }
  listar(estado: EstadoPago | '' = '', page = 0, size = 10): Observable<Page<Pago>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Page<Pago>>(`${this.api}/admin/pagos`, { params });
  }
  validar(id: number): Observable<Pago> { return this.http.patch<Pago>(`${this.api}/admin/pagos/${id}/validar`, {}); }
  rechazar(id: number, motivo: string): Observable<Pago> { return this.http.patch<Pago>(`${this.api}/admin/pagos/${id}/rechazar`, { motivo }); }
}
