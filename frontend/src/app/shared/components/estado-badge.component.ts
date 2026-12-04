import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';
import { EtiquetaPipe } from '../pipes/etiqueta.pipe';

/** Componente reutilizable con @Input (comunicacion padre -> hijo). */
@Component({
  selector: 'app-estado-badge',
  standalone: true,
  imports: [NgClass, EtiquetaPipe],
  template: `<span class="badge rounded-pill px-3 py-2" [ngClass]="clase">{{ estado | etiqueta }}</span>`
})
export class EstadoBadgeComponent {
  @Input({ required: true }) estado!: string;
  get clase(): string {
    switch (this.estado) {
      case 'CONFIRMADA': case 'VALIDADO': case 'PAGADO': case 'ACTIVA': return 'text-bg-success';
      case 'PENDIENTE_PAGO': case 'PENDIENTE': case 'MANTENIMIENTO': return 'text-bg-warning';
      case 'PAGO_EN_REVISION': case 'EN_REVISION': case 'ADELANTO': return 'text-bg-info';
      case 'CANCELADA': case 'RECHAZADO': case 'INACTIVA': return 'text-bg-danger';
      default: return 'text-bg-secondary';
    }
  }
}
