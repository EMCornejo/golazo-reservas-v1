import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Disponibilidad, EstadoReserva, Page, Reserva, ReservaManualRequest, ReservaRequest, TipoCancha } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ReservaService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  disponibilidad(fecha: string, tipo?: TipoCancha | null): Observable<Disponibilidad> {
    let params = new HttpParams().set('fecha', fecha);
    if (tipo) params = params.set('tipo', tipo);
    return this.http.get<Disponibilidad>(`${this.api}/disponibilidad`, { params });
  }
  crear(r: ReservaRequest): Observable<Reserva> { return this.http.post<Reserva>(`${this.api}/reservas`, r); }
  mis(page = 0, size = 10): Observable<Page<Reserva>> {
    return this.http.get<Page<Reserva>>(`${this.api}/reservas/mis`, { params: { page, size } });
  }
  detalle(id: number): Observable<Reserva> { return this.http.get<Reserva>(`${this.api}/reservas/${id}`); }
  cancelar(id: number, motivo?: string): Observable<Reserva> { return this.http.patch<Reserva>(`${this.api}/reservas/${id}/cancelar`, { motivo }); }

  // ----- Administrador -----
  filtrar(f: { estado?: EstadoReserva | ''; fecha?: string; canchaId?: number | null; page?: number; size?: number }): Observable<Page<Reserva>> {
    let params = new HttpParams().set('page', f.page ?? 0).set('size', f.size ?? 10);
    if (f.estado) params = params.set('estado', f.estado);
    if (f.fecha) params = params.set('fecha', f.fecha);
    if (f.canchaId) params = params.set('canchaId', f.canchaId);
    return this.http.get<Page<Reserva>>(`${this.api}/admin/reservas`, { params });
  }
  detalleAdmin(id: number): Observable<Reserva> { return this.http.get<Reserva>(`${this.api}/admin/reservas/${id}`); }
  manual(r: ReservaManualRequest): Observable<Reserva> { return this.http.post<Reserva>(`${this.api}/admin/reservas`, r); }
  modificar(id: number, r: Partial<ReservaRequest>): Observable<Reserva> { return this.http.put<Reserva>(`${this.api}/admin/reservas/${id}`, r); }
  cancelarAdmin(id: number, motivo?: string): Observable<Reserva> { return this.http.patch<Reserva>(`${this.api}/admin/reservas/${id}/cancelar`, { motivo }); }
  completar(id: number): Observable<Reserva> { return this.http.patch<Reserva>(`${this.api}/admin/reservas/${id}/completar`, {}); }
}
