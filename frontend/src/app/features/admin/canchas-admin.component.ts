import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CanchaService } from '../../core/services/cancha.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { Cancha, EstadoCancha, TIPOS_CANCHA, TipoCancha } from '../../core/models/models';
import { EstadoBadgeComponent } from '../../shared/components/estado-badge.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { mensajeError } from '../../shared/utils';

/** HU-08: CRUD de canchas. */
@Component({
  selector: 'app-canchas-admin',
  standalone: true,
  imports: [ReactiveFormsModule, EstadoBadgeComponent, SolesPipe, HoraPipe, EtiquetaPipe],
  template: `
  <div class="page-header"><h1>Canchas</h1><button class="btn btn-primary" (click)="nueva()"><i class="bi bi-plus-lg"></i> Nueva cancha</button></div>
  <div class="row g-3">
    <div [class]="editando() ? 'col-xl-7' : 'col-12'"><div class="card"><div class="card-body table-responsive">
      <table class="table mb-0"><thead><tr><th>Nombre</th><th>Tipo</th><th>Cap.</th><th>Tarifa</th><th>Horario</th><th>Estado</th><th></th></tr></thead>
        <tbody>@for (c of canchas(); track c.id) {
          <tr><td class="fw-semibold">{{ c.nombre }}</td><td>{{ c.tipo | etiqueta }}</td><td>{{ c.capacidad }}</td><td>{{ c.tarifaHora | soles }}</td>
            <td>{{ c.horaApertura | hora }}–{{ c.horaCierre | hora }}</td><td><app-estado-badge [estado]="c.estado" /></td>
            <td class="text-nowrap text-end"><button class="btn btn-sm btn-outline-primary me-1" (click)="editar(c)" aria-label="Editar"><i class="bi bi-pencil"></i></button>
              <div class="btn-group"><button class="btn btn-sm btn-outline-secondary dropdown-toggle" data-bs-toggle="dropdown">Estado</button>
                <ul class="dropdown-menu dropdown-menu-end">@for (e of estados; track e) { <li><button class="dropdown-item" (click)="estado(c, e)">{{ e | etiqueta }}</button></li> }
                  <li><hr class="dropdown-divider"></li><li><button class="dropdown-item text-danger" (click)="eliminar(c)">Eliminar</button></li></ul></div></td></tr>
        }</tbody></table>
    </div></div></div>
    @if (editando()) {
      <div class="col-xl-5"><form class="card fade-in" [formGroup]="form" (ngSubmit)="guardar()"><div class="card-body row g-3">
        <h2 class="h5 col-12">{{ editId ? 'Editar cancha' : 'Nueva cancha' }}</h2>
        <div class="col-12"><label class="form-label">Nombre</label><input class="form-control" formControlName="nombre" [class.is-invalid]="inv('nombre')"><div class="invalid-feedback">Entre 3 y 60 caracteres.</div></div>
        <div class="col-md-6"><label class="form-label">Tipo</label><select class="form-select" formControlName="tipo">@for (t of tipos; track t.valor) { <option [value]="t.valor">{{ t.etiqueta }}</option> }</select></div>
        <div class="col-md-6"><label class="form-label">Estado</label><select class="form-select" formControlName="estado">@for (e of estados; track e) { <option [value]="e">{{ e | etiqueta }}</option> }</select></div>
        <div class="col-md-6"><label class="form-label">Capacidad</label><input type="number" class="form-control" formControlName="capacidad" [class.is-invalid]="inv('capacidad')"><div class="invalid-feedback">Entre 2 y 30.</div></div>
        <div class="col-md-6"><label class="form-label">Tarifa por hora (S/)</label><input type="number" step="0.5" class="form-control" formControlName="tarifaHora" [class.is-invalid]="inv('tarifaHora')"><div class="invalid-feedback">Mayor o igual a 1.</div></div>
        <div class="col-md-6"><label class="form-label">Apertura</label><input type="time" step="3600" class="form-control" formControlName="horaApertura"></div>
        <div class="col-md-6"><label class="form-label">Cierre</label><input type="time" step="3600" class="form-control" formControlName="horaCierre"></div>
        <div class="col-12"><label class="form-label">Descripción</label><textarea class="form-control" rows="2" formControlName="descripcion"></textarea></div>
        <div class="col-12 d-flex gap-2"><button class="btn btn-primary flex-fill">Guardar</button><button type="button" class="btn btn-outline-secondary" (click)="editando.set(false)">Cancelar</button></div>
      </div></form></div>
    }
  </div>`
})
export class CanchasAdminComponent implements OnInit {
  private srv = inject(CanchaService);
  private notif = inject(NotificacionService);
  private fb = inject(FormBuilder);
  tipos = TIPOS_CANCHA;
  estados: EstadoCancha[] = ['ACTIVA', 'MANTENIMIENTO', 'INACTIVA'];
  canchas = signal<Cancha[]>([]);
  editando = signal(false);
  editId: number | null = null;

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(60)]],
    tipo: ['FUTBOL_7' as TipoCancha, Validators.required],
    capacidad: [14, [Validators.required, Validators.min(2), Validators.max(30)]],
    tarifaHora: [80, [Validators.required, Validators.min(1)]],
    horaApertura: ['08:00', Validators.required],
    horaCierre: ['23:00', Validators.required],
    estado: ['ACTIVA' as EstadoCancha, Validators.required],
    descripcion: ['', Validators.maxLength(500)]
  });

  ngOnInit() { this.cargar(); }
  cargar() { this.srv.todas().subscribe(c => this.canchas.set(c)); }
  inv(c: keyof typeof this.form.controls) { const f = this.form.controls[c]; return f.invalid && f.touched; }
  nueva() { this.editId = null; this.form.reset(); this.editando.set(true); }
  editar(c: Cancha) {
    this.editId = c.id;
    this.form.reset({ ...c, horaApertura: c.horaApertura.substring(0, 5), horaCierre: c.horaCierre.substring(0, 5), descripcion: c.descripcion ?? '' });
    this.editando.set(true);
  }
  guardar() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    const op = this.editId ? this.srv.actualizar(this.editId, v) : this.srv.crear(v);
    op.subscribe({ next: () => { this.notif.exito('Cancha guardada'); this.editando.set(false); this.cargar(); }, error: e => this.notif.error(mensajeError(e)) });
  }
  estado(c: Cancha, e: EstadoCancha) {
    this.srv.cambiarEstado(c.id, e).subscribe({ next: () => { this.notif.exito('Estado actualizado'); this.cargar(); }, error: err => this.notif.error(mensajeError(err)) });
  }
  eliminar(c: Cancha) {
    if (!confirm(`¿Eliminar ${c.nombre}?`)) return;
    this.srv.eliminar(c.id).subscribe({ next: () => { this.notif.exito('Cancha eliminada'); this.cargar(); }, error: e => this.notif.error(mensajeError(e)) });
  }
}
