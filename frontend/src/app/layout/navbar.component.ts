import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
  <nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top" style="min-height:64px">
    <div class="container-fluid px-lg-4">
      <a class="navbar-brand d-flex align-items-center gap-2 fw-bold" routerLink="/">
        <img src="assets/favicon.svg" width="32" height="32" alt="">
        <span style="font-family:'Barlow Condensed';font-size:1.5rem;letter-spacing:.03em">GOLAZO<span class="text-warning">RESERVAS</span></span>
      </a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav" aria-label="Menú">
        <span class="navbar-toggler-icon"></span></button>
      <div class="collapse navbar-collapse" id="nav">
        <ul class="navbar-nav me-auto">
          @if (auth.autenticado() && !auth.esAdmin()) {
            <li class="nav-item"><a class="nav-link" routerLink="/reservar" routerLinkActive="active">Reservar</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/mis-reservas" routerLinkActive="active">Mis reservas</a></li>
          }
          @if (auth.esAdmin()) {
            <li class="nav-item"><a class="nav-link" routerLink="/admin" routerLinkActive="active">Panel administrativo</a></li>
          }
        </ul>
        <div class="d-flex gap-2 align-items-center">
          @if (auth.usuario(); as u) {
            <div class="dropdown">
              <button class="btn btn-outline-light dropdown-toggle" data-bs-toggle="dropdown">
                <i class="bi bi-person-circle me-1"></i>{{ u.nombres }}</button>
              <ul class="dropdown-menu dropdown-menu-end">
                <li><span class="dropdown-item-text small text-muted">{{ u.correo }}</span></li>
                <li><hr class="dropdown-divider"></li>
                <li><button class="dropdown-item" (click)="auth.logout()"><i class="bi bi-box-arrow-right me-2"></i>Cerrar sesión</button></li>
              </ul>
            </div>
          } @else {
            <a class="btn btn-outline-light" routerLink="/login">Iniciar sesión</a>
            <a class="btn btn-lime" routerLink="/registro">Crear cuenta</a>
          }
        </div>
      </div>
    </div>
  </nav>`
})
export class NavbarComponent { auth = inject(AuthService); }
