export interface ApiError {
  message?: string;
  violations?: Array<{ field: string; message: string }>;
}

export type Genero = 'MASCULINO' | 'FEMENINO' | 'OTRO';

export interface Cliente {
  id: number;
  nombre: string;
  genero: Genero | null;
  edad: number | null;
  identificacion: string;
  direccion: string | null;
  telefono: string | null;
  estado: boolean;
}

export interface ClientePayload {
  nombre: string;
  genero: Genero | null;
  edad: number | null;
  identificacion: string;
  direccion: string;
  telefono: string;
  contrasena: string;
  estado: boolean;
}

export type ClientePatchPayload = Partial<ClientePayload>;

export interface Cuenta {
  numeroCuenta: string;
  tipoCuenta: 'AHORRO' | 'CORRIENTE';
  saldoInicial: number;
  estado: boolean;
  clienteId: number;
}

export type CuentaPayload = Cuenta;
export type CuentaPatchPayload = Partial<CuentaPayload>;

export interface Movimiento {
  id: number;
  fecha: string;
  tipoMovimiento: 'CREDITO' | 'DEBITO';
  valor: number;
  saldo: number;
  numeroCuenta: string;
}

export interface MovimientoPayload {
  fecha: string | null;
  tipoMovimiento: 'CREDITO' | 'DEBITO';
  valor: number | null;
  numeroCuenta: string;
}

export interface ReporteMovimiento {
  fecha: string;
  tipoMovimiento: 'CREDITO' | 'DEBITO';
  valor: number;
  saldoDisponible: number;
}

export interface ReporteCuenta {
  numeroCuenta: string;
  tipoCuenta: 'AHORRO' | 'CORRIENTE';
  saldo: number;
  totalCreditos: number;
  totalDebitos: number;
  movimientos: ReporteMovimiento[];
}

export interface ReporteResponse {
  clienteId: number;
  clienteNombre: string;
  desde: string;
  hasta: string;
  cuentas: ReporteCuenta[];
  pdfBase64: string | null;
}

export interface Notice {
  type: 'success' | 'error';
  title: string;
  detail: string;
}

export interface FeedbackState {
  notice: Notice;
  validations: string[];
}
