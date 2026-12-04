import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Bloqueo, Dashboard, Page, Parametro, Reporte, Usuario } from '../models/models';

/** Data service del panel administrativo: dashboard, clientes, reportes, bloqueos y parametros. */
@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/admin`;

  dashboard(): Observable<Dashboard> { return this.http.get<Dashboard>(`${this.api}/dashboard`); }
  clientes(q = '', page = 0, size = 10): Observable<Page<Usuario>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (q) params = params.set('q', q);
    return this.http.get<Page<Usuario>>(`${this.api}/clientes`, { params });
  }
  reporte(desde: string, hasta: string): Observable<Reporte> {
    return this.http.get<Reporte>(`${this.api}/reportes`, { params: { desde, hasta } });
  }
  bloqueos(): Observable<Bloqueo[]> { return this.http.get<Bloqueo[]>(`${this.api}/bloqueos`); }
  bloquear(b: Partial<Bloqueo>): Observable<Bloqueo> { return this.http.post<Bloqueo>(`${this.api}/bloqueos`, b); }
  desbloquear(id: number): Observable<void> { return this.http.delete<void>(`${this.api}/bloqueos/${id}`); }
  parametros(): Observable<Parametro[]> { return this.http.get<Parametro[]>(`${this.api}/parametros`); }
  guardarParametros(valores: Record<string, string>): Observable<Parametro[]> {
    return this.http.put<Parametro[]>(`${this.api}/parametros`, { valores });
  }
}
