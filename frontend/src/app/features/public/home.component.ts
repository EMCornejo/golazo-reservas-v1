import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CanchaService } from '../../core/services/cancha.service';
import { AuthService } from '../../core/services/auth.service';
import { Cancha } from '../../core/models/models';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink, SolesPipe, EtiquetaPipe, HoraPipe],
  template: `
  <section class="hero py-5">
    <div class="container py-lg-5">
      <div class="row align-items-center g-5">
        <div class="col-lg-7">
          <span class="badge bg-warning text-dark mb-3 px-3 py-2">Complejo Deportivo El Golazo</span>
          <h1 class="hero-title mb-3">Tu cancha,<br>a un clic.<br><span style="color:var(--gr-lime)">Sin cruces.</span></h1>
          <p class="lead text-white-50 mb-4">Consulta la disponibilidad en tiempo real, reserva en menos de 4 pasos e informa tu pago por Yape, Plin o transferencia.</p>
          <div class="d-flex flex-wrap gap-2">
            <a class="btn btn-lime btn-lg" [routerLink]="auth.autenticado() ? auth.rutaInicio() : '/registro'">Reservar ahora</a>
            @if (!auth.autenticado()) { <a class="btn btn-outline-light btn-lg" routerLink="/login">Ya tengo cuenta</a> }
          </div>
        </div>
        <div class="col-lg-5">
          <div class="row g-3 text-center">
            @for (s of stats; track s.t) {
              <div class="col-6"><div class="p-4 rounded-4" style="background:rgba(0,0,0,.25)">
                <div class="display-6 fw-bold" style="font-family:'Barlow Condensed';color:var(--gr-lime)">{{ s.v }}</div>
                <div class="small text-white-50">{{ s.t }}</div></div></div>
            }
          </div>
        </div>
      </div>
    </div>
  </section>
  <section class="container py-5">
    <div class="page-header"><h2 class="h1">Nuestras canchas</h2></div>
    <div class="row g-4">
      @for (c of canchas(); track c.id) {
        <div class="col-md-6 col-lg-4"><div class="card h-100"><div class="card-body">
          <div class="d-flex justify-content-between align-items-start mb-2">
            <h3 class="h4 mb-0">{{ c.nombre }}</h3><span class="badge text-bg-dark">{{ c.tipo | etiqueta }}</span></div>
          <p class="text-muted small mb-3">{{ c.descripcion }}</p>
          <div class="d-flex justify-content-between small">
            <span><i class="bi bi-people me-1"></i>{{ c.capacidad }} jugadores</span>
            <span><i class="bi bi-clock me-1"></i>{{ c.horaApertura | hora }} – {{ c.horaCierre | hora }}</span></div>
          <div class="mt-3 fs-4 fw-bold text-primary">{{ c.tarifaHora | soles }} <small class="fs-6 text-muted fw-normal">/ hora</small></div>
        </div></div></div>
      } @empty { <p class="text-muted">Inicia el backend para ver las canchas disponibles.</p> }
    </div>
  </section>`
})
export class HomeComponent implements OnInit {
  private canchaService = inject(CanchaService);
  auth = inject(AuthService);
  canchas = signal<Cancha[]>([]);
  stats = [{ v: '6', t: 'canchas' }, { v: '15 h', t: 'de atención diaria' }, { v: '24/7', t: 'reservas en línea' }, { v: '0', t: 'cruces de horario' }];
  ngOnInit() { this.canchaService.activas().subscribe({ next: c => this.canchas.set(c), error: () => {} }); }
}
