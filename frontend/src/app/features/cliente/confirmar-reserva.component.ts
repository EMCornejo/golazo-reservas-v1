import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { CanchaService } from '../../core/services/cancha.service';
import { ReservaService } from '../../core/services/reserva.service';
import { NotificacionService } from '../../core/services/notificacion.service';
import { Cancha } from '../../core/models/models';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { mensajeError } from '../../shared/utils';

/** HU-04: formulario de reserva con datos precargados desde query params. */
@Component({
  selector: 'app-confirmar-reserva',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, SolesPipe, EtiquetaPipe],
  templateUrl: './confirmar-reserva.component.html'
})
export class ConfirmarReservaComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private fb = inject(FormBuilder);
  private canchas = inject(CanchaService);
  private reservas = inject(ReservaService);
  private notif = inject(NotificacionService);

  cancha = signal<Cancha | null>(null);
  enviando = signal(false);
  conflicto = signal('');
  fecha = ''; inicio = ''; fin = ''; horas = 1;

  form = this.fb.nonNullable.group({
    jugadores: [10, [Validators.required, Validators.min(1), Validators.max(30)]],
    nombreEquipo: ['', Validators.maxLength(60)],
    observaciones: ['', Validators.maxLength(300)]
  });

  ngOnInit() {
    const q = this.route.snapshot.queryParamMap;
    const id = Number(q.get('canchaId'));
    this.fecha = q.get('fecha') ?? ''; this.inicio = q.get('inicio') ?? ''; this.fin = q.get('fin') ?? '';
    if (!id || !this.fecha || !this.inicio || !this.fin) { this.router.navigate(['/reservar']); return; }
    this.horas = Number(this.fin.substring(0, 2)) - Number(this.inicio.substring(0, 2));
    this.canchas.activas().subscribe(l => {
      const c = l.find(x => x.id === id) ?? null;
      this.cancha.set(c);
      if (c) { this.form.controls.jugadores.setValidators([Validators.required, Validators.min(1), Validators.max(c.capacidad)]); this.form.controls.jugadores.setValue(c.capacidad); }
    });
  }

  get total(): number { return (this.cancha()?.tarifaHora ?? 0) * this.horas; }

  confirmar() {
    if (this.form.invalid || !this.cancha()) { this.form.markAllAsTouched(); return; }
    this.enviando.set(true); this.conflicto.set('');
    this.reservas.crear({ canchaId: this.cancha()!.id, fecha: this.fecha, horaInicio: this.inicio, horaFin: this.fin, ...this.form.getRawValue() }).subscribe({
      next: r => { this.notif.exito(`Reserva ${r.codigo} registrada. Informa tu pago para confirmarla.`); this.router.navigate(['/mis-reservas', r.id]); },
      error: (e: HttpErrorResponse) => {
        this.enviando.set(false);
        if (e.status === 409) this.conflicto.set(mensajeError(e));
        else this.notif.error(mensajeError(e));
      }
    });
  }

  volver() { this.router.navigate(['/reservar'], { queryParams: { fecha: this.fecha, tipo: this.cancha()?.tipo } }); }
}
