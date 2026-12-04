import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { PagoService } from '../../core/services/pago.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { EstadoPago, Page, Pago } from '../../core/models/models';
import { EstadoBadgeComponent } from '../../shared/components/estado-badge.component';
import { PaginadorComponent } from '../../shared/components/paginador.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { mensajeError } from '../../shared/utils';

/** HU-10: validar o rechazar pagos (rechazo con motivo obligatorio). */
@Component({
  selector: 'app-pagos-admin',
  standalone: true,
  imports: [FormsModule, EstadoBadgeComponent, PaginadorComponent, SolesPipe, EtiquetaPipe],
  template: `
  <div class="page-header"><h1>Pagos</h1>
    <div class="btn-group">
      @for (e of filtros; track e.v) { <button class="btn" [class.btn-primary]="estado === e.v" [class.btn-outline-primary]="estado !== e.v" (click)="estado = e.v; cargar(0)">{{ e.t }}</button> }
    </div></div>
  <div class="card"><div class="card-body table-responsive">
    <table class="table mb-0">
      <thead><tr><th>Reserva</th><th>Cliente</th><th>Cancha / horario</th><th>Monto</th><th>Medio</th><th>Operación</th><th>Estado</th><th></th></tr></thead>
      <tbody>
        @for (p of page()?.content ?? []; track p.id) {
          <tr><td class="small">{{ p.reservaCodigo }}</td><td>{{ p.cliente }}</td>
            <td class="small">{{ p.cancha }}<br>{{ p.fechaReserva }} {{ p.horario }}</td>
            <td><strong>{{ p.monto | soles }}</strong><br><small class="text-muted">de {{ p.totalReserva | soles }}</small></td>
            <td>{{ p.medio | etiqueta }}</td><td class="small">{{ p.numeroOperacion || '—' }}<br><span class="text-muted">{{ p.fechaPago }}</span></td>
            <td><app-estado-badge [estado]="p.estado" />@if (p.motivoRechazo) { <div class="small text-danger">{{ p.motivoRechazo }}</div> }</td>
            <td class="text-nowrap">@if (p.estado === 'EN_REVISION') {
              <button class="btn btn-sm btn-success me-1" (click)="validar(p)"><i class="bi bi-check-lg"></i> Validar</button>
              <button class="btn btn-sm btn-outline-danger" (click)="rechazando = p; motivo = ''"><i class="bi bi-x-lg"></i></button> }</td></tr>
        } @empty { <tr><td colspan="8" class="text-center text-muted py-4">No hay pagos.</td></tr> }
      </tbody>
    </table>
    @if (page(); as pg) { <app-paginador [page]="pg.page" [totalPages]="pg.totalPages" [totalElements]="pg.totalElements" (cambiar)="cargar($event)" /> }
  </div></div>
  @if (rechazando; as p) {
    <div class="modal d-block" style="background:rgba(0,0,0,.45)" tabindex="-1"><div class="modal-dialog modal-dialog-centered"><div class="modal-content">
      <div class="modal-header"><h2 class="modal-title h5">Rechazar pago de {{ p.monto | soles }}</h2><button class="btn-close" (click)="rechazando = null"></button></div>
      <div class="modal-body"><label class="form-label" for="mot">Motivo (obligatorio)</label>
        <textarea id="mot" class="form-control" rows="3" [(ngModel)]="motivo" maxlength="250" placeholder="Ej.: El número de operación no figura en el estado de cuenta"></textarea></div>
      <div class="modal-footer"><button class="btn btn-outline-secondary" (click)="rechazando = null">Volver</button>
        <button class="btn btn-danger" [disabled]="motivo.trim().length < 5" (click)="rechazar()">Rechazar pago</button></div>
    </div></div></div>
  }`
})
export class PagosAdminComponent implements OnInit {
  private pagos = inject(PagoService);
  private notif = inject(NotificacionService);
  filtros: { v: EstadoPago | ''; t: string }[] = [{ v: 'EN_REVISION', t: 'Por validar' }, { v: 'VALIDADO', t: 'Validados' }, { v: 'RECHAZADO', t: 'Rechazados' }, { v: '', t: 'Todos' }];
  estado: EstadoPago | '' = 'EN_REVISION';
  page = signal<Page<Pago> | null>(null);
  rechazando: Pago | null = null;
  motivo = '';

  ngOnInit() { this.cargar(0); }
  cargar(p: number) { this.pagos.listar(this.estado, p).subscribe(pg => this.page.set(pg)); }
  validar(p: Pago) {
    this.pagos.validar(p.id).subscribe({ next: () => { this.notif.exito('Pago validado. La reserva fue actualizada.'); this.cargar(this.page()?.page ?? 0); }, error: e => this.notif.error(mensajeError(e)) });
  }
  rechazar() {
    const p = this.rechazando!;
    this.pagos.rechazar(p.id, this.motivo.trim()).subscribe({ next: () => { this.notif.aviso('Pago rechazado.'); this.rechazando = null; this.cargar(this.page()?.page ?? 0); }, error: e => this.notif.error(mensajeError(e)) });
  }
}
