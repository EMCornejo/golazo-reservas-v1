import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest, RegistroRequest, Usuario } from '../models/models';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private storage = inject(TokenStorageService);
  private router = inject(Router);
  private readonly url = `${environment.apiUrl}/auth`;

  private usuarioSig = signal<Usuario | null>(this.storage.usuario());
  readonly usuario = this.usuarioSig.asReadonly();
  readonly autenticado = computed(() => this.usuarioSig() !== null);
  readonly esAdmin = computed(() => this.usuarioSig()?.rol === 'ADMIN');

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.url}/login`, data).pipe(tap(r => this.iniciarSesion(r)));
  }
  registro(data: RegistroRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.url}/registro`, data).pipe(tap(r => this.iniciarSesion(r)));
  }
  token(): string | null { return this.storage.token(); }

  rutaInicio(): string { return this.esAdmin() ? '/admin/dashboard' : '/reservar'; }

  logout(redirigir = true): void {
    this.storage.limpiar();
    this.usuarioSig.set(null);
    if (redirigir) this.router.navigate(['/login']);
  }

  private iniciarSesion(r: AuthResponse): void {
    this.storage.guardar(r.token, r.usuario, r.expiraEnMs);
    this.usuarioSig.set(r.usuario);
  }
}
