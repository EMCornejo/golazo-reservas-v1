import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cancha, EstadoCancha, TipoCancha } from '../models/models';

@Injectable({ providedIn: 'root' })
export class CanchaService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  activas(tipo?: TipoCancha | null): Observable<Cancha[]> {
    let params = new HttpParams();
    if (tipo) params = params.set('tipo', tipo);
    return this.http.get<Cancha[]>(`${this.api}/canchas`, { params });
  }
  todas(): Observable<Cancha[]> { return this.http.get<Cancha[]>(`${this.api}/admin/canchas`); }
  crear(c: Partial<Cancha>): Observable<Cancha> { return this.http.post<Cancha>(`${this.api}/admin/canchas`, c); }
  actualizar(id: number, c: Partial<Cancha>): Observable<Cancha> { return this.http.put<Cancha>(`${this.api}/admin/canchas/${id}`, c); }
  cambiarEstado(id: number, estado: EstadoCancha): Observable<Cancha> {
    return this.http.patch<Cancha>(`${this.api}/admin/canchas/${id}/estado`, { estado });
  }
  eliminar(id: number): Observable<void> { return this.http.delete<void>(`${this.api}/admin/canchas/${id}`); }
}
