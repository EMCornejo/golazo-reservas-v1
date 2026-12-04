import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../core/services/admin.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { Parametro } from '../../core/models/models';
import { mensajeError } from '../../shared/utils';

@Component({
  selector: 'app-parametros',
  standalone: true,
  imports: [FormsModule],
  template: `
  <div class="page-header"><h1>Parámetros del negocio</h1></div>
  <div class="card" style="max-width:760px"><div class="card-body">
    <p class="text-muted small">Estos valores se aplican inmediatamente a las nuevas reservas, sin modificar el código.</p>
    @for (p of params(); track p.clave) {
      <div class="row align-items-center mb-3"><label class="col-md-8 col-form-label" [for]="p.clave">{{ p.descripcion }}</label>
        <div class="col-md-4"><input class="form-control" [id]="p.clave" [(ngModel)]="p.valor"></div></div>
    }
    <button class="btn btn-primary" (click)="guardar()">Guardar cambios</button>
  </div></div>`
})
export class ParametrosComponent implements OnInit {
  private admin = inject(AdminService);
  private notif = inject(NotificacionService);
  params = signal<Parametro[]>([]);
  ngOnInit() { this.admin.parametros().subscribe(p => this.params.set(p)); }
  guardar() {
    const valores = Object.fromEntries(this.params().map(p => [p.clave, String(p.valor)]));
    this.admin.guardarParametros(valores).subscribe({ next: p => { this.params.set(p); this.notif.exito('Parámetros actualizados'); }, error: e => this.notif.error(mensajeError(e)) });
  }
}
