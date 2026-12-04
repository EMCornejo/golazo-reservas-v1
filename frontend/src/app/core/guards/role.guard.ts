import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Rol } from '../models/models';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';

/** RoleGuard: verifica que el rol del usuario coincida con data.roles de la ruta. */
export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const roles = (route.data['roles'] ?? []) as Rol[];
  const rol = auth.usuario()?.rol;
  if (rol && roles.includes(rol)) return true;
  inject(NotificacionService).aviso('No tienes permisos para acceder a esa sección');
  return inject(Router).createUrlTree([auth.autenticado() ? auth.rutaInicio() : '/login']);
};
