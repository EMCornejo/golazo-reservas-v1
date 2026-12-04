import { HttpErrorResponse } from '@angular/common/http';

/** Fecha actual en la zona horaria del negocio (America/Lima), igual que el backend. */
export function hoyISO(): string {
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Lima', year: 'numeric', month: '2-digit', day: '2-digit' }).format(new Date());
}
export function toISO(d: Date): string {
  const z = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${z(d.getMonth() + 1)}-${z(d.getDate())}`;
}
export function sumarDias(iso: string, dias: number): string {
  const [y, m, d] = iso.split('-').map(Number);
  return toISO(new Date(y, m - 1, d + dias));
}
export function mensajeError(e: unknown, defecto = 'No se pudo completar la operación'): string {
  if (e instanceof HttpErrorResponse) {
    const campos = e.error?.campos as Record<string, string> | undefined;
    if (campos && Object.keys(campos).length) return Object.values(campos).join('. ');
    return e.error?.message ?? defecto;
  }
  return defecto;
}
