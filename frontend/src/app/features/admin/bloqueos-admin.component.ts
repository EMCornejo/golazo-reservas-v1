import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AdminService } from '../../core/services/admin.service';
import { CanchaService } from '../../core/services/cancha.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { Bloqueo, Cancha } from '../../core/models/models';
import { HoraPipe } from '../../shared/pipes/hora.pipe';
import { hoyISO, mensajeError } from '../../shared/utils';

/** HU-11: bloquear horarios por mantenimiento o eventos. */
@Component({
  selector: 'app-bloqueos-admin',
  standalone: true,
  imports: [ReactiveFormsModule, HoraPipe],
  template: `
  <div class="page-header"><h1>Bloqueos de horario</h1></div>
  <div class="row g-3">
    <div class="col-lg-4"><form class="card" [formGroup]="form" (ngSubmit)="crear()"><div class="card-body row g-3">
      <h2 class="h5 col-12">Nuevo bloqueo</h2>
      <div class="col-12"><label class="form-label">Cancha</label><select class="form-select" formControlName="canchaId">@for (c of canchas(); track c.id) { <option [ngValue]="c.id">{{ c.nombre }}</option> }</select></div>
      <div class="col-12"><label class="form-label">Fecha</label><input type="date" class="form-control" formControlName="fecha" [min]="hoy"></div>
      <div class="col-6"><label class="form-label">Desde</label><select class="form-select" formControlName="horaInicio">@for (h of horas; track h) { <option>{{ h }}</option> }</select></div>
      <div class="col-6"><label class="form-label">Hasta</label><select class="form-select" formControlName="horaFin">@for (h of horas; track h) { <option>{{ h }}</option> }</select></div>
      <div class="col-12"><label class="form-label">Motivo</label><input class="form-control" formControlName="motivo" placeholder="Mantenimiento del grass"></div>
      <div class="col-12"><button class="btn btn-primary w-100" [disabled]="form.invalid">Bloquear horario</button></div>
    </div></form></div>
    <div class="col-lg-8"><div class="card"><div class="card-body table-responsive">
      <table class="table mb-0"><thead><tr><th>Fecha</th><th>Cancha</th><th>Horario</th><th>Motivo</th><th>Registrado por</th><th></th></tr></thead>
        <tbody>@for (b of bloqueos(); track b.id) {
          <tr><td>{{ b.fecha }}</td><td>{{ b.canchaNombre }}</td><td>{{ b.horaInicio | hora }}–{{ b.horaFin | hora }}</td><td>{{ b.motivo }}</td><td class="small">{{ b.creadoPor }}</td>
            <td><button class="btn btn-sm btn-outline-danger" (click)="eliminar(b)" aria-label="Eliminar"><i class="bi bi-trash"></i></button></td></tr>
        } @empty { <tr><td colspan="6" class="text-center text-muted py-4">No hay bloqueos vigentes.</td></tr> }</tbody></table>
    </div></div></div>
  </div>`
})
export class BloqueosAdminComponent implements OnInit {
  private admin = inject(AdminService);
  private canchaSrv = inject(CanchaService);
  private notif = inject(NotificacionService);
  private fb = inject(FormBuilder);
  hoy = hoyISO();
  horas = Array.from({ length: 16 }, (_, i) => `${String(8 + i).padStart(2, '0')}:00`);
  canchas = signal<Cancha[]>([]);
  bloqueos = signal<Bloqueo[]>([]);
  form = this.fb.nonNullable.group({
    canchaId: [0, [Validators.required, Validators.min(1)]], fecha: [this.hoy, Validators.required],
    horaInicio: ['08:00', Validators.required], horaFin: ['10:00', Validators.required],
    motivo: ['', [Validators.required, Validators.maxLength(200)]]
  });
  ngOnInit() {
    this.canchaSrv.todas().subscribe(c => { this.canchas.set(c); if (c[0]) this.form.controls.canchaId.setValue(c[0].id); });
    this.cargar();
  }
  cargar() { this.admin.bloqueos().subscribe(b => this.bloqueos.set(b)); }
  crear() {
    this.admin.bloquear(this.form.getRawValue()).subscribe({ next: () => { this.notif.exito('Horario bloqueado'); this.form.controls.motivo.reset(''); this.cargar(); }, error: e => this.notif.error(mensajeError(e)) });
  }
  eliminar(b: Bloqueo) { this.admin.desbloquear(b.id).subscribe({ next: () => this.cargar(), error: e => this.notif.error(mensajeError(e)) }); }
}
