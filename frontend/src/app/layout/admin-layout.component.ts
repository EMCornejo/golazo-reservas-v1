import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <ul class="nav flex-column gap-1">
        @for (i of items; track i.ruta) {
          <li class="nav-item"><a class="nav-link text-nowrap" [routerLink]="i.ruta" routerLinkActive="active"><i class="bi" [class]="i.icono"></i>{{ i.texto }}</a></li>
        }
      </ul>
    </aside>
    <section class="admin-content fade-in"><router-outlet /></section>
  </div>`
})
export class AdminLayoutComponent {
  items = [
    { ruta: 'dashboard', texto: 'Dashboard', icono: 'bi-speedometer2' },
    { ruta: 'reservas', texto: 'Reservas', icono: 'bi-calendar-week' },
    { ruta: 'pagos', texto: 'Pagos', icono: 'bi-cash-coin' },
    { ruta: 'canchas', texto: 'Canchas', icono: 'bi-grid-3x3-gap' },
    { ruta: 'bloqueos', texto: 'Bloqueos', icono: 'bi-cone-striped' },
    { ruta: 'clientes', texto: 'Clientes', icono: 'bi-people' },
    { ruta: 'reportes', texto: 'Reportes', icono: 'bi-bar-chart-line' },
    { ruta: 'parametros', texto: 'Parámetros', icono: 'bi-sliders' }
  ];
}
