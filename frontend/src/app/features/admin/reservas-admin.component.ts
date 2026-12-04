import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ReservaService } from '../../core/services/reserva.service';
import { CanchaService } from '../../core/services/cancha.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { Cancha, EstadoReserva, Page, Reserva } from '../../core/models/models';
import { EstadoBadgeComponent } from '../../shared/components/estado-badge.component';
import { PaginadorComponent } from '../../shared/components/paginador.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { hoyISO, mensajeError } from '../../shared/utils';

@Component({
  selector: 'app-reservas-admin',
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule, DatePipe, EstadoBadgeComponent, PaginadorComponent, SolesPipe, HoraPipe, EtiquetaPipe],
  templateUrl: './reservas-admin.component.html'
})
export class ReservasAdminComponent implements OnInit {
  private reservas = inject(ReservaService);
  private canchasSrv = inject(CanchaService);
  private notif = inject(NotificacionService);
  private fb = inject(FormBuilder);

  estados: EstadoReserva[] = ['PENDIENTE_PAGO', 'PAGO_EN_REVISION', 'CONFIRMADA', 'CANCELADA', 'COMPLETADA'];
  horas = Array.from({ length: 16 }, (_, i) => `${String(8 + i).padStart(2, '0')}:00`);
  canchas = signal<Cancha[]>([]);
  page = signal<Page<Reserva> | null>(null);
  filtro = { estado: '' as EstadoReserva | '', fecha: '', canchaId: null as number | null };
  detalle = signal<Reserva | null>(null);
  modo = signal<'ninguno' | 'nueva' | 'editar'>('ninguno');
  hoy = hoyISO();

  form = this.fb.nonNullable.group({
    canchaId: [0, [Validators.required, Validators.min(1)]],
    fecha: [this.hoy, Validators.required],
    horaInicio: ['18:00', Validators.required],
    horaFin: ['19:00', Validators.required],
    jugadores: [10, [Validators.required, Validators.min(1)]],
    clientePresencial: [''],
    nombreEquipo: [''],
    observaciones: [''],
    confirmada: [true]
  });

  ngOnInit() { this.canchasSrv.todas().subscribe(c => this.canchas.set(c)); this.cargar(0); }

  cargar(p: number) { this.reservas.filtrar({ ...this.filtro, page: p }).subscribe(pg => this.page.set(pg)); }
  limpiar() { this.filtro = { estado: '', fecha: '', canchaId: null }; this.cargar(0); }
  ver(r: Reserva) { this.reservas.detalleAdmin(r.id).subscribe(d => { this.detalle.set(d); this.modo.set('ninguno'); }); }

  nueva() { this.detalle.set(null); this.form.reset({ canchaId: this.canchas()[0]?.id ?? 0, fecha: this.hoy, horaInicio: '18:00', horaFin: '19:00', jugadores: 10, confirmada: true }); this.modo.set('nueva'); }
  editar(r: Reserva) {
    this.form.reset({ canchaId: r.canchaId, fecha: r.fecha, horaInicio: r.horaInicio.substring(0, 5), horaFin: r.horaFin.substring(0, 5), jugadores: r.jugadores, observaciones: r.observaciones ?? '' });
    this.modo.set('editar');
  }

  guardar() {
    const v = this.form.getRawValue();
    const ok = (msg: string) => (r: Reserva) => { this.notif.exito(msg); this.modo.set('ninguno'); this.detalle.set(r); this.cargar(this.page()?.page ?? 0); };
    const err = (e: unknown) => this.notif.error(mensajeError(e));
    if (this.modo() === 'nueva') {
      if (!v.clientePresencial.trim()) { this.notif.aviso('Ingresa el nombre del cliente'); return; }
      this.reservas.manual(v).subscribe({ next: ok('Reserva manual registrada'), error: err });
    } else {
      this.reservas.modificar(this.detalle()!.id, v).subscribe({ next: ok('Reserva reprogramada'), error: err });
    }
  }

  cancelar(r: Reserva) {
    const motivo = prompt('Motivo de la cancelación:');
    if (motivo === null) return;
    this.reservas.cancelarAdmin(r.id, motivo).subscribe({ next: d => { this.detalle.set(d); this.notif.exito('Reserva cancelada'); this.cargar(this.page()?.page ?? 0); }, error: e => this.notif.error(mensajeError(e)) });
  }
  completar(r: Reserva) {
    this.reservas.completar(r.id).subscribe({ next: d => { this.detalle.set(d); this.cargar(this.page()?.page ?? 0); }, error: e => this.notif.error(mensajeError(e)) });
  }
  activa(r: Reserva) { return ['PENDIENTE_PAGO', 'PAGO_EN_REVISION', 'CONFIRMADA'].includes(r.estado); }
}
