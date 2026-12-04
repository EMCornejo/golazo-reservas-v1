import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ReservaService } from '../../core/services/reserva.service';
import { Page, Reserva } from '../../core/models/models';
import { EstadoBadgeComponent } from '../../shared/components/estado-badge.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { PaginadorComponent } from '../../shared/components/paginador.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';

@Component({
  selector: 'app-mis-reservas',
  standalone: true,
  imports: [RouterLink, EstadoBadgeComponent, LoadingComponent, PaginadorComponent, SolesPipe, HoraPipe],
  template: `
  <div class="container py-4 fade-in">
    <div class="page-header"><h1>Mis reservas</h1><a class="btn btn-primary" routerLink="/reservar"><i class="bi bi-plus-lg"></i> Nueva reserva</a></div>
    @if (cargando()) { <app-loading /> } @else { @if (page(); as p) {
      @if (p.content.length === 0) {
        <div class="card"><div class="card-body text-center py-5"><i class="bi bi-calendar-x fs-1 text-muted"></i>
          <p class="mt-3">Aún no tienes reservas.</p><a class="btn btn-primary" routerLink="/reservar">Reservar mi primera cancha</a></div></div>
      } @else {
        <div class="row g-3">
          @for (r of p.content; track r.id) {
            <div class="col-md-6 col-xl-4"><a class="card h-100 text-decoration-none text-reset" [routerLink]="['/mis-reservas', r.id]"><div class="card-body">
              <div class="d-flex justify-content-between mb-2"><small class="text-muted">{{ r.codigo }}</small><app-estado-badge [estado]="r.estado" /></div>
              <h2 class="h4 mb-1">{{ r.canchaNombre }}</h2>
              <p class="mb-2"><i class="bi bi-calendar3 me-1"></i>{{ r.fecha }} · {{ r.horaInicio | hora }}–{{ r.horaFin | hora }}</p>
              <div class="d-flex justify-content-between"><span class="fw-bold text-primary">{{ r.total | soles }}</span>
                <small>Pago: <app-estado-badge [estado]="r.estadoPago" /></small></div>
            </div></a></div>
          }
        </div>
        <app-paginador [page]="p.page" [totalPages]="p.totalPages" [totalElements]="p.totalElements" (cambiar)="cargar($event)" />
      }
    }}
  </div>`
})
export class MisReservasComponent implements OnInit {
  private service = inject(ReservaService);
  page = signal<Page<Reserva> | null>(null);
  cargando = signal(true);
  ngOnInit() { this.cargar(0); }
  cargar(n: number) {
    this.cargando.set(true);
    this.service.mis(n, 9).subscribe({ next: p => { this.page.set(p); this.cargando.set(false); }, error: () => this.cargando.set(false) });
  }
}
