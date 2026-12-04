import { Injectable } from '@angular/core';
import { Usuario } from '../models/models';

/**
 * Patron SINGLETON en Angular: providedIn 'root' crea una unica instancia compartida.
 * Se usa sessionStorage para que el token se elimine al cerrar el navegador.
 */
@Injectable({ providedIn: 'root' })
export class TokenStorageService {
  private readonly TOKEN = 'gr_token';
  private readonly USER = 'gr_user';
  private readonly EXP = 'gr_exp';

  guardar(token: string, usuario: Usuario, expiraEnMs: number): void {
    sessionStorage.setItem(this.TOKEN, token);
    sessionStorage.setItem(this.USER, JSON.stringify(usuario));
    sessionStorage.setItem(this.EXP, String(Date.now() + expiraEnMs));
  }
  token(): string | null {
    const exp = Number(sessionStorage.getItem(this.EXP) ?? 0);
    if (!exp || Date.now() > exp) { this.limpiar(); return null; }
    return sessionStorage.getItem(this.TOKEN);
  }
  usuario(): Usuario | null {
    const raw = sessionStorage.getItem(this.USER);
    return raw && this.token() ? JSON.parse(raw) as Usuario : null;
  }
  limpiar(): void { [this.TOKEN, this.USER, this.EXP].forEach(k => sessionStorage.removeItem(k)); }
}
