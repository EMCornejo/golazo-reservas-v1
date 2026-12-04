import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../core/services/admin.service';
import { Reporte } from '../../core/models/models';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { hoyISO, sumarDias, mensajeError } from '../../shared/utils';
import { NotificacionService } from '../../core/services/notificacion.service';

/** HU-14: ocupacion e ingresos por periodo, por cancha y por medio de pago; exportable a CSV. */
@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [FormsModule, SolesPipe, EtiquetaPipe],
  template: `
  <div class="page-header"><h1>Reportes</h1>
    <div class="d-flex gap-2 align-items-end flex-wrap">
      <div><label class="form-label small">Desde</label><input type="date" class="form-control" [(ngModel)]="desde"></div>
      <div><label class="form-label small">Hasta</label><input type="date" class="form-control" [(ngModel)]="hasta"></div>
      <button class="btn btn-primary" (click)="cargar()">Generar</button>
      <button class="btn btn-outline-primary" (click)="exportar()" [disabled]="!r()"><i class="bi bi-download"></i> CSV</button>
    </div></div>
  @if (r(); as r) {
    <div class="row g-3">
      <div class="col-xl-7"><div class="card h-100"><div class="card-body">
        <h2 class="h5 mb-3">Ocupación por cancha</h2>
        @for (o of r.ocupacion; track o.cancha) {
          <div class="mb-3"><div class="d-flex justify-content-between small mb-1"><strong>{{ o.cancha }}</strong>
            <span>{{ o.horasReservadas }} / {{ o.horasDisponibles }} h · {{ o.porcentaje }} %</span></div>
            <div class="bar"><span [style.width.%]="o.porcentaje"></span></div></div>
        }
      </div></div></div>
      <div class="col-xl-5">
        <div class="card mb-3"><div class="card-body"><div class="text-muted small">Ingresos validados del periodo</div>
          <div class="display-6 fw-bold text-primary" style="font-family:'Barlow Condensed'">{{ r.totalIngresos | soles }}</div></div></div>
        <div class="card mb-3"><div class="card-body"><h2 class="h6">Por medio de pago</h2>
          <table class="table table-sm mb-0">@for (i of r.ingresosPorMedio; track i.concepto) { <tr><td>{{ i.concepto | etiqueta }}</td><td>{{ i.cantidad }}</td><td class="text-end">{{ i.monto | soles }}</td></tr> }
            @empty { <tr><td class="text-muted">Sin pagos validados.</td></tr> }</table></div></div>
        <div class="card"><div class="card-body"><h2 class="h6">Facturación por cancha (reservas confirmadas)</h2>
          <table class="table table-sm mb-0">@for (i of r.ingresosPorCancha; track i.concepto) { <tr><td>{{ i.concepto }}</td><td>{{ i.cantidad }}</td><td class="text-end">{{ i.monto | soles }}</td></tr> }
            @empty { <tr><td class="text-muted">Sin reservas confirmadas.</td></tr> }</table></div></div>
      </div>
    </div>
  }`
})
export class ReportesComponent implements OnInit {
  private admin = inject(AdminService);
  private notif = inject(NotificacionService);
  hasta = hoyISO();
  desde = sumarDias(this.hasta, -30);
  r = signal<Reporte | null>(null);
  ngOnInit() { this.cargar(); }
  cargar() { this.admin.reporte(this.desde, sumarDias(this.hasta, 0)).subscribe({ next: r => this.r.set(r), error: e => this.notif.error(mensajeError(e)) }); }
  exportar() {
    const r = this.r(); if (!r) return;
    const filas = [['Cancha', 'Reservas', 'Horas reservadas', 'Horas disponibles', 'Ocupacion %'],
      ...r.ocupacion.map(o => [o.cancha, o.reservas, o.horasReservadas, o.horasDisponibles, o.porcentaje]),
      [], ['Medio de pago', 'Pagos', 'Monto'], ...r.ingresosPorMedio.map(i => [i.concepto, i.cantidad, i.monto])];
    const csv = filas.map(f => f.join(',')).join('\n');
    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8' }));
    a.download = `reporte_${r.desde}_${r.hasta}.csv`; a.click();
  }
}
