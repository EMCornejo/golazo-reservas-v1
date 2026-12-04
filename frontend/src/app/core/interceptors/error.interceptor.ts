import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';

/** Manejo centralizado de errores HTTP: sesion expirada, sin conexion y errores del servidor. */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const notif = inject(NotificacionService);
  return next(req).pipe(catchError((err: HttpErrorResponse) => {
    if (err.status === 0) notif.error('No se pudo conectar con el servidor. Verifica que la API esté en ejecución.');
    else if (err.status === 401 && !req.url.includes('/auth/login')) {
      notif.aviso('Tu sesión expiró. Inicia sesión nuevamente.');
      auth.logout();
    } else if (err.status >= 500) notif.error(err.error?.message ?? 'Ocurrió un error inesperado.');
    return throwError(() => err);
  }));
};
