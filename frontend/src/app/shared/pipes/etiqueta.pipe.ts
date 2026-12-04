import { Pipe, PipeTransform } from '@angular/core';

const ETIQUETAS: Record<string, string> = {
  PENDIENTE_PAGO: 'Pendiente de pago', PAGO_EN_REVISION: 'Pago en revisión', CONFIRMADA: 'Confirmada',
  CANCELADA: 'Cancelada', COMPLETADA: 'Completada', EN_REVISION: 'En revisión', VALIDADO: 'Validado', RECHAZADO: 'Rechazado',
  PENDIENTE: 'Pendiente', ADELANTO: 'Adelanto', PAGADO: 'Pagado', FUTBOL_7: 'Fútbol 7', FUTBOL_5: 'Fútbol 5',
  LOSA_MULTIUSOS: 'Losa multiusos', ACTIVA: 'Activa', MANTENIMIENTO: 'En mantenimiento', INACTIVA: 'Inactiva',
  YAPE: 'Yape', PLIN: 'Plin', TRANSFERENCIA: 'Transferencia', EFECTIVO: 'Efectivo', WEB: 'Web', MANUAL: 'Manual'
};

/** Convierte codigos del backend en textos legibles. */
@Pipe({ name: 'etiqueta', standalone: true })
export class EtiquetaPipe implements PipeTransform {
  transform(v: string | null | undefined): string { return v ? (ETIQUETAS[v] ?? v) : '—'; }
}
