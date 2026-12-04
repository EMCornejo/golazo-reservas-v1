import { Injectable, signal } from '@angular/core';

export interface Toast { id: number; tipo: 'success' | 'danger' | 'warning' | 'info'; texto: string; }

/** Servicio de comunicacion entre componentes: cualquier componente publica mensajes y el ToastContainer los muestra. */
@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private seq = 0;
  readonly toasts = signal<Toast[]>([]);

  exito(texto: string) { this.push('success', texto); }
  error(texto: string) { this.push('danger', texto); }
  aviso(texto: string) { this.push('warning', texto); }
  info(texto: string) { this.push('info', texto); }
  cerrar(id: number) { this.toasts.update(l => l.filter(t => t.id !== id)); }

  private push(tipo: Toast['tipo'], texto: string) {
    const id = ++this.seq;
    this.toasts.update(l => [...l, { id, tipo, texto }]);
    setTimeout(() => this.cerrar(id), 5000);
  }
}
