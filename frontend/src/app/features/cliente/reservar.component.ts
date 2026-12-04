import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ReservaService } from '../../core/services/reserva.service';
import { CanchaDisponibilidad, Disponibilidad, Franja, TIPOS_CANCHA, TipoCancha } from '../../core/models/models';
import { LoadingComponent } from '../../shared/components/loading.component';
import { SolesPipe } from '../../shared/pipes/soles.pipe';
import { HoraPipe } from '../../shared/pipes/hora.pipe';
import { EtiquetaPipe } from '../../shared/pipes/etiqueta.pipe';
import { hoyISO, sumarDias } from '../../shared/utils';

interface Seleccion { cancha: CanchaDisponibilidad; inicio: string; fin: string; total: number; }

/** HU-03: calendario de disponibilidad. Fecha y tipo viajan como query params (?fecha=&tipo=). */
@Component({
  selector: 'app-reservar',
  standalone: true,
  imports: [FormsModule, LoadingComponent, SolesPipe, HoraPipe, EtiquetaPipe],
  templateUrl: './reservar.component.html'
})
export class ReservarComponent implements OnInit {
  private reservas = inject(ReservaService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  tipos = TIPOS_CANCHA;
  hoy = hoyISO();
  maxFecha = sumarDias(this.hoy, 30);
  fecha = signal(this.hoy);
  tipo = signal<TipoCancha>('FUTBOL_7');
  data = signal<Disponibilidad | null>(null);
  cargando = signal(false);
  seleccion = signal<Seleccion | null>(null);

  horas = computed(() => this.data()?.canchas[0]?.franjas.map(f => f.inicio) ?? []);
  sinLibres = computed(() => !!this.data() && this.data()!.canchas.every(c => c.franjas.every(f => f.estado !== 'DISPONIBLE')));
  columnas = computed(() => `90px repeat(${this.data()?.canchas.length ?? 1}, minmax(120px, 1fr))`);

  ngOnInit() {
    this.route.queryParamMap.subscribe(q => {
      const f = q.get('fecha'); const t = q.get('tipo') as TipoCancha | null;
      this.fecha.set(f && f >= this.hoy && f <= this.maxFecha ? f : this.hoy);
      this.tipo.set(t && this.tipos.some(x => x.valor === t) ? t : 'FUTBOL_7');
      this.cargar();
    });
  }

  cambiarFiltros(fecha: string, tipo: TipoCancha) {
    this.router.navigate([], { queryParams: { fecha, tipo }, queryParamsHandling: 'merge' });
  }
  moverDia(d: number) {
    const n = sumarDias(this.fecha(), d);
    if (n >= this.hoy && n <= this.maxFecha) this.cambiarFiltros(n, this.tipo());
  }

  cargar() {
    this.cargando.set(true); this.seleccion.set(null);
    this.reservas.disponibilidad(this.fecha(), this.tipo()).subscribe({
      next: d => { this.data.set(d); this.cargando.set(false); },
      error: () => this.cargando.set(false)
    });
  }

  franja(c: CanchaDisponibilidad, hora: string): Franja | undefined { return c.franjas.find(f => f.inicio === hora); }

  seleccionada(c: CanchaDisponibilidad, f: Franja): boolean {
    const s = this.seleccion();
    return !!s && s.cancha.canchaId === c.canchaId && f.inicio >= s.inicio && f.fin <= s.fin;
  }

  /** Un clic selecciona 1 hora; un clic en la franja contigua de la misma cancha extiende a 2 horas. */
  elegir(c: CanchaDisponibilidad, f: Franja) {
    if (f.estado !== 'DISPONIBLE') return;
    const s = this.seleccion();
    if (s && s.cancha.canchaId === c.canchaId && s.total === this.franja(c, s.inicio)!.tarifa) {
      if (f.inicio === s.fin) { this.seleccion.set({ ...s, fin: f.fin, total: s.total + f.tarifa }); return; }
      const previa = c.franjas.find(x => x.fin === s.inicio);
      if (previa && previa.inicio === f.inicio) { this.seleccion.set({ ...s, inicio: f.inicio, total: s.total + f.tarifa }); return; }
    }
    this.seleccion.set({ cancha: c, inicio: f.inicio, fin: f.fin, total: f.tarifa });
  }

  texto(f: Franja, tarifa: number) {
    switch (f.estado) {
      case 'DISPONIBLE': return new SolesPipe().transform(tarifa);
      case 'OCUPADA': return 'Reservado';
      case 'MI_RESERVA': return 'Tuya';
      case 'BLOQUEADA': return 'Bloqueado';
      default: return '—';
    }
  }

  continuar() {
    const s = this.seleccion(); if (!s) return;
    this.router.navigate(['/reservar/confirmar'], { queryParams: { canchaId: s.cancha.canchaId, fecha: this.fecha(), inicio: s.inicio.substring(0, 5), fin: s.fin.substring(0, 5) } });
  }
}
