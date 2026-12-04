export type Rol = 'ADMIN' | 'CLIENTE';
export type TipoCancha = 'FUTBOL_7' | 'FUTBOL_5' | 'LOSA_MULTIUSOS';
export type EstadoCancha = 'ACTIVA' | 'MANTENIMIENTO' | 'INACTIVA';
export type EstadoReserva = 'PENDIENTE_PAGO' | 'PAGO_EN_REVISION' | 'CONFIRMADA' | 'CANCELADA' | 'COMPLETADA';
export type EstadoPago = 'EN_REVISION' | 'VALIDADO' | 'RECHAZADO';
export type MedioPago = 'EFECTIVO' | 'TRANSFERENCIA' | 'YAPE' | 'PLIN';
export type EstadoFranja = 'DISPONIBLE' | 'OCUPADA' | 'BLOQUEADA' | 'MI_RESERVA' | 'PASADA';

export interface Usuario {
  id: number; nombres: string; apellidos: string; dni: string; celular: string; correo: string; rol: Rol; fechaRegistro?: string;
}
export interface AuthResponse { token: string; tipo: string; expiraEnMs: number; usuario: Usuario; }
export interface LoginRequest { correo: string; password: string; }
export interface RegistroRequest {
  nombres: string; apellidos: string; dni: string; celular: string; correo: string; password: string; aceptaTerminos: boolean;
}
export interface Cancha {
  id: number; nombre: string; tipo: TipoCancha; capacidad: number; tarifaHora: number;
  horaApertura: string; horaCierre: string; estado: EstadoCancha; descripcion?: string;
}
export interface Franja { inicio: string; fin: string; estado: EstadoFranja; tarifa: number; }
export interface CanchaDisponibilidad { canchaId: number; nombre: string; tipo: TipoCancha; capacidad: number; tarifaHora: number; franjas: Franja[]; }
export interface Disponibilidad { fecha: string; tipo: TipoCancha | null; canchas: CanchaDisponibilidad[]; }

export interface PagoResumen { id: number; monto: number; medio: MedioPago; numeroOperacion?: string; fechaPago: string; estado: EstadoPago; motivoRechazo?: string; }
export interface Historial { estadoAnterior?: string; estadoNuevo: string; usuario: string; detalle?: string; fecha: string; }
export interface Reserva {
  id: number; codigo: string; canchaId: number; canchaNombre: string; canchaTipo: TipoCancha; fecha: string;
  horaInicio: string; horaFin: string; jugadores: number; nombreEquipo?: string; observaciones?: string;
  total: number; adelanto: number; saldo: number; pagadoValidado: number; estado: EstadoReserva; estadoPago: 'PENDIENTE' | 'ADELANTO' | 'PAGADO';
  origen: 'WEB' | 'MANUAL'; cliente: string; clienteCorreo?: string; expiraEn?: string; fechaCreacion: string; cancelable: boolean;
  pagos: PagoResumen[]; historial: Historial[];
}
export interface ReservaRequest {
  canchaId: number; fecha: string; horaInicio: string; horaFin: string; jugadores: number; nombreEquipo?: string; observaciones?: string;
}
export interface ReservaManualRequest extends ReservaRequest { clientePresencial: string; confirmada: boolean; }
export interface PagoRequest { monto: number; medio: MedioPago; numeroOperacion?: string; fechaPago: string; }
export interface Pago {
  id: number; reservaId: number; reservaCodigo: string; cliente: string; cancha: string; fechaReserva: string; horario: string;
  totalReserva: number; monto: number; medio: MedioPago; numeroOperacion?: string; fechaPago: string; estado: EstadoPago;
  motivoRechazo?: string; validadoPor?: string; fechaValidacion?: string; fechaRegistro: string;
}
export interface Bloqueo { id: number; canchaId: number; canchaNombre: string; fecha: string; horaInicio: string; horaFin: string; motivo: string; creadoPor: string; }
export interface Page<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }
export interface Dashboard {
  reservasHoy: number; ocupacionHoy: number; pagosPendientes: number; ingresosHoy: number;
  clientesRegistrados: number; canchasActivas: number; proximasReservas: Reserva[];
}
export interface OcupacionItem { cancha: string; reservas: number; horasReservadas: number; horasDisponibles: number; porcentaje: number; }
export interface IngresoItem { concepto: string; cantidad: number; monto: number; }
export interface Reporte { desde: string; hasta: string; ocupacion: OcupacionItem[]; ingresosPorCancha: IngresoItem[]; ingresosPorMedio: IngresoItem[]; totalIngresos: number; }
export interface Parametro { clave: string; valor: string; descripcion: string; }
export interface ApiError { status: number; message: string; campos?: Record<string, string>; }

export const TIPOS_CANCHA: { valor: TipoCancha; etiqueta: string }[] = [
  { valor: 'FUTBOL_7', etiqueta: 'Fútbol 7' },
  { valor: 'FUTBOL_5', etiqueta: 'Fútbol 5' },
  { valor: 'LOSA_MULTIUSOS', etiqueta: 'Losa multiusos' }
];
export const MEDIOS_PAGO: { valor: MedioPago; etiqueta: string }[] = [
  { valor: 'YAPE', etiqueta: 'Yape' }, { valor: 'PLIN', etiqueta: 'Plin' },
  { valor: 'TRANSFERENCIA', etiqueta: 'Transferencia' }, { valor: 'EFECTIVO', etiqueta: 'Efectivo' }
];
