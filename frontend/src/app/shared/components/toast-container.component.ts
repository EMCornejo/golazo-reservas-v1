import { Component, inject } from '@angular/core';
import { NotificacionService } from '../../core/services/notificacion.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  template: `
  <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1100">
    @for (t of notif.toasts(); track t.id) {
      <div class="toast show align-items-center border-0 fade-in" [class]="'text-bg-' + t.tipo" role="alert">
        <div class="d-flex"><div class="toast-body">{{ t.texto }}</div>
          <button type="button" class="btn-close btn-close-white me-2 m-auto" (click)="notif.cerrar(t.id)" aria-label="Cerrar"></button></div>
      </div>
    }
  </div>`
})
export class ToastContainerComponent { notif = inject(NotificacionService); }
