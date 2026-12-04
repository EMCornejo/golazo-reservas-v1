import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';
import { AdminService } from '../../core/services/admin.service';
import { Page, Usuario } from '../../core/models/models';
import { PaginadorComponent } from '../../shared/components/paginador.component';

/** HU-13: clientes registrados con busqueda (debounce) y paginacion del servidor. */
@Component({
  selector: 'app-clientes-admin',
  standalone: true,
  imports: [FormsModule, DatePipe, PaginadorComponent],
  template: `
  <div class="page-header"><h1>Clientes</h1>
    <input class="form-control" style="max-width:320px" placeholder="Buscar por nombre, DNI o correo" [ngModel]="q" (ngModelChange)="buscar$.next($event)"></div>
  <div class="card"><div class="card-body table-responsive">
    <table class="table mb-0"><thead><tr><th>Cliente</th><th>DNI</th><th>Celular</th><th>Correo</th><th>Registro</th></tr></thead>
      <tbody>@for (u of page()?.content ?? []; track u.id) {
        <tr><td class="fw-semibold">{{ u.nombres }} {{ u.apellidos }}</td><td>{{ u.dni }}</td><td>{{ u.celular }}</td><td>{{ u.correo }}</td><td class="small">{{ u.fechaRegistro | date:'dd/MM/yyyy' }}</td></tr>
      } @empty { <tr><td colspan="5" class="text-center text-muted py-4">Sin resultados.</td></tr> }</tbody></table>
    @if (page(); as p) { <app-paginador [page]="p.page" [totalPages]="p.totalPages" [totalElements]="p.totalElements" (cambiar)="cargar($event)" /> }
  </div></div>`
})
export class ClientesAdminComponent implements OnInit {
  private admin = inject(AdminService);
  page = signal<Page<Usuario> | null>(null);
  q = '';
  buscar$ = new Subject<string>();
  ngOnInit() {
    this.buscar$.pipe(debounceTime(300), distinctUntilChanged()).subscribe(q => { this.q = q; this.cargar(0); });
    this.cargar(0);
  }
  cargar(p: number) { this.admin.clientes(this.q, p).subscribe(pg => this.page.set(pg)); }
}
