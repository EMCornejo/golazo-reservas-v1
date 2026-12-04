import { Routes } from '@angular/router';
import { authGuard, invitadoGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./features/public/home.component').then(m => m.HomeComponent), title: 'GolazoReservas' },
  { path: 'login', canActivate: [invitadoGuard], loadComponent: () => import('./features/auth/login.component').then(m => m.LoginComponent), title: 'Iniciar sesión' },
  { path: 'registro', canActivate: [invitadoGuard], loadComponent: () => import('./features/auth/registro.component').then(m => m.RegistroComponent), title: 'Crear cuenta' },
  {
    path: '', canActivate: [authGuard, roleGuard], data: { roles: ['CLIENTE'] },
    children: [
      { path: 'reservar', loadComponent: () => import('./features/cliente/reservar.component').then(m => m.ReservarComponent), title: 'Reservar cancha' },
      { path: 'reservar/confirmar', loadComponent: () => import('./features/cliente/confirmar-reserva.component').then(m => m.ConfirmarReservaComponent), title: 'Confirmar reserva' },
      { path: 'mis-reservas', loadComponent: () => import('./features/cliente/mis-reservas.component').then(m => m.MisReservasComponent), title: 'Mis reservas' },
      { path: 'mis-reservas/:id', loadComponent: () => import('./features/cliente/detalle-reserva.component').then(m => m.DetalleReservaComponent), title: 'Detalle de reserva' }
    ]
  },
  {
    path: 'admin', canActivate: [authGuard, roleGuard], data: { roles: ['ADMIN'] },
    loadComponent: () => import('./layout/admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', loadComponent: () => import('./features/admin/dashboard.component').then(m => m.DashboardComponent), title: 'Dashboard' },
      { path: 'reservas', loadComponent: () => import('./features/admin/reservas-admin.component').then(m => m.ReservasAdminComponent), title: 'Reservas' },
      { path: 'pagos', loadComponent: () => import('./features/admin/pagos-admin.component').then(m => m.PagosAdminComponent), title: 'Pagos' },
      { path: 'canchas', loadComponent: () => import('./features/admin/canchas-admin.component').then(m => m.CanchasAdminComponent), title: 'Canchas' },
      { path: 'bloqueos', loadComponent: () => import('./features/admin/bloqueos-admin.component').then(m => m.BloqueosAdminComponent), title: 'Bloqueos' },
      { path: 'clientes', loadComponent: () => import('./features/admin/clientes-admin.component').then(m => m.ClientesAdminComponent), title: 'Clientes' },
      { path: 'reportes', loadComponent: () => import('./features/admin/reportes.component').then(m => m.ReportesComponent), title: 'Reportes' },
      { path: 'parametros', loadComponent: () => import('./features/admin/parametros.component').then(m => m.ParametrosComponent), title: 'Parámetros' }
    ]
  },
  { path: '**', redirectTo: '' }
];
