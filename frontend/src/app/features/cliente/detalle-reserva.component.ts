import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { ReservaService } from '../../core/services/reserva.service';
import { PagoService } from '../../core/services/pago.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { MEDIOS_PAGO, MedioPago, Reserva } from '../../core/models/models';
import { EstadoBadgeComponent } from '../../shared/components/estado-badge.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { hoyISO, mensajeError } from '../../shared/utils';

/** HU-05/06/07: detalle, informar pago y cancelar. El :id llega por route param (withComponentInputBinding). */
@Component({
  selector: 'app-detalle-reserva',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DatePipe, EstadoBadgeComponent, LoadingComponent, SolesPipe, HoraPipe, EtiquetaPipe],
  templateUrl: './detalle-reserva.component.html'
})
export class DetalleReservaComponent implements OnInit {
  @Input() id!: string;
  private reservas = inject(ReservaService);
  private pagos = inject(PagoService);
  private notif = inject(NotificacionService);
  private fb = inject(FormBuilder);

  reserva = signal<Reserva | null>(null);
  enviando = signal(false);
  medios = MEDIOS_PAGO;
  hoy = hoyISO();

  form = this.fb.nonNullable.group({
    monto: [0, [Validators.required, Validators.min(0.01)]],
    medio: ['YAPE' as MedioPago, Validators.required],
    numeroOperacion: ['', [Validators.pattern(/^[A-Za-z0-9-]{6,20}$/)]],
    fechaPago: [this.hoy, Validators.required]
  });

  ngOnInit() { this.cargar(); }

  cargar() {
    this.reservas.detalle(Number(this.id)).subscribe(r => {
      this.reserva.set(r);
      const pendiente = r.total - r.pagos.filter(p => p.estado !== 'RECHAZADO').reduce((a, p) => a + p.monto, 0);
      this.form.controls.monto.setValidators([Validators.required, Validators.min(0.01), Validators.max(pendiente)]);
      this.form.controls.monto.setValue(r.pagadoValidado > 0 ? pendiente : Math.min(r.adelanto, pendiente));
    });
  }

  get puedePagar(): boolean {
    const r = this.reserva();
    if (!r || !['PENDIENTE_PAGO', 'PAGO_EN_REVISION', 'CONFIRMADA'].includes(r.estado)) return false;
    return r.pagos.filter(p => p.estado !== 'RECHAZADO').reduce((a, p) => a + p.monto, 0) < r.total;
  }
  get requiereOperacion(): boolean { return this.form.controls.medio.value !== 'EFECTIVO'; }

  informarPago() {
    const op = this.form.controls.numeroOperacion.value.trim();
    if (this.requiereOperacion && !op) { this.form.controls.numeroOperacion.setErrors({ required: true }); }
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.enviando.set(true);
    const v = this.form.getRawValue();
    this.pagos.informar(this.reserva()!.id, { ...v, numeroOperacion: op || undefined }).subscribe({
      next: () => { this.notif.exito('Pago informado. El administrador lo validará en breve.'); this.enviando.set(false); this.form.controls.numeroOperacion.reset(''); this.cargar(); },
      error: e => { this.notif.error(mensajeError(e)); this.enviando.set(false); }
    });
  }

  cancelar() {
    if (!confirm('¿Seguro que deseas cancelar esta reserva? El horario quedará libre.')) return;
    this.reservas.cancelar(this.reserva()!.id).subscribe({
      next: r => { this.reserva.set(r); this.notif.exito('Reserva cancelada.'); },
      error: e => this.notif.error(mensajeError(e))
    });
  }
}
