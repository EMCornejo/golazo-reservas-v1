import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../core/services/admin.service';
import { Dashboard } from '../../core/models/models';
import { EstadoBadgeComponent } from '../../shared/components/estado-badge.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, EstadoBadgeComponent, LoadingComponent, SolesPipe, HoraPipe],
  template: `
  <div class="page-header"><h1>Dashboard</h1><button class="btn btn-outline-primary" (click)="cargar()"><i class="bi bi-arrow-clockwise"></i> Actualizar</button></div>
  @if (d(); as d) {
    <div class="row g-3 mb-4">
      @for (k of [
        { t: 'Reservas de hoy', v: '' + d.reservasHoy, i: 'bi-calendar-check' },
        { t: 'Ocupación del día', v: d.ocupacionHoy + ' %', i: 'bi-pie-chart' },
        { t: 'Pagos por validar', v: '' + d.pagosPendientes, i: 'bi-hourglass-split' },
        { t: 'Ingresos del día', v: (d.ingresosHoy | soles), i: 'bi-cash-stack' }
      ]; track k.t) {
        <div class="col-sm-6 col-xl-3"><div class="card card-kpi h-100"><div class="card-body d-flex justify-content-between">
          <div><div class="text-muted small mb-2">{{ k.t }}</div><div class="kpi-value">{{ k.v }}</div></div>
          <div class="kpi-icon"><i class="bi" [class]="k.i"></i></div></div></div></div>
      }
    </div>
    @if (d.pagosPendientes > 0) {
      <div class="alert alert-info d-flex justify-content-between align-items-center">
        <span>Tienes {{ d.pagosPendientes }} pago(s) esperando validación.</span><a class="btn btn-sm btn-primary" routerLink="/admin/pagos">Revisar pagos</a></div>
    }
    <div class="card"><div class="card-body">
      <h2 class="h5">Agenda de hoy · {{ d.canchasActivas }} canchas activas · {{ d.clientesRegistrados }} clientes</h2>
      <div class="table-responsive"><table class="table mb-0">
        <thead><tr><th>Horario</th><th>Cancha</th><th>Cliente</th><th>Total</th><th>Estado</th><th>Pago</th></tr></thead>
        <tbody>
          @for (r of d.proximasReservas; track r.id) {
            <tr><td>{{ r.horaInicio | hora }}–{{ r.horaFin | hora }}</td><td>{{ r.canchaNombre }}</td><td>{{ r.cliente }}</td>
              <td>{{ r.total | soles }}</td><td><app-estado-badge [estado]="r.estado" /></td><td><app-estado-badge [estado]="r.estadoPago" /></td></tr>
          } @empty { <tr><td colspan="6" class="text-muted text-center py-4">No hay reservas para hoy.</td></tr> }
        </tbody></table></div>
    </div></div>
  } @else { <app-loading /> }`
})
export class DashboardComponent implements OnInit {
  private admin = inject(AdminService);
  d = signal<Dashboard | null>(null);
  ngOnInit() { this.cargar(); }
  cargar() { this.admin.dashboard().subscribe(d => this.d.set(d)); }
}
