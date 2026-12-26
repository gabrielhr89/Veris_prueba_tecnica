import { AbstractControl, ValidationErrors } from '@angular/forms';

/** Longitudes máximas, iguales o menores que las columnas de la base. */
export const MAXIMO = {
  usuario: 60,
  clave: 72,
  correo: 120,
  destinatarios: 1250,
  motivo: 200,
} as const;

export const FECHA_MINIMA = '2000-01-01';
export const FECHA_MAXIMA = '2100-12-31';

export function fechaValida(control: AbstractControl): ValidationErrors | null {
  const valor: string = control.value ?? '';
  if (!valor) return null;
  const correcta = /^\d{4}-\d{2}-\d{2}$/.test(valor) && valor >= FECHA_MINIMA && valor <= FECHA_MAXIMA;
  return correcta ? null : { fecha: true };
}

const CORREO = /^[^\s@,;]+@[^\s@,;]+\.[^\s@,;]{2,}$/;

export const separarCorreos = (texto: string): string[] =>
  texto.split(/[,;]/).map(c => c.trim()).filter(Boolean);

export function correosValidos(control: AbstractControl): ValidationErrors | null {
  const correos = separarCorreos(control.value ?? '');
  if (!correos.length) return { required: true };
  if (correos.length > 10) return { maximoCorreos: true };
  if (correos.some(c => c.length > MAXIMO.correo)) return { correoLargo: true };
  const malo = correos.find(c => !CORREO.test(c));
  return malo ? { correo: malo } : null;
}

export function noSoloEspacios(control: AbstractControl): ValidationErrors | null {
  return String(control.value ?? '').trim() ? null : { required: true };
}

/** Suma meses a una fecha yyyy-mm-dd; si el día no existe, usa el último del mes. */
export function sumarMeses(fecha: string, meses: number): string {
  const [a, m, d] = fecha.split('-').map(Number);
  const ultimoDia = new Date(Date.UTC(a, m - 1 + meses + 1, 0)).getUTCDate();
  return new Date(Date.UTC(a, m - 1 + meses, Math.min(d, ultimoDia))).toISOString().slice(0, 10);
}

export function errorDeRango(desde: string, hasta: string, maximoMeses = 3): string {
  if (!desde || !hasta) return '';
  if (hasta < desde) return 'No puede ser anterior a la fecha desde.';
  return hasta > sumarMeses(desde, maximoMeses) ? `El rango máximo es de ${maximoMeses} meses.` : '';
}

export function mensajeError(errores: ValidationErrors | null): string {
  if (!errores) return '';
  if (errores['required']) return 'Campo obligatorio.';
  if (errores['correo']) return `Correo no válido: ${errores['correo']}`;
  if (errores['fecha']) return 'Fecha no válida.';
  if (errores['correoLargo']) return `Cada correo admite máximo ${MAXIMO.correo} caracteres.`;
  if (errores['maximoCorreos']) return 'Máximo 10 correos.';
  if (errores['maxlength']) return `Máximo ${errores['maxlength'].requiredLength} caracteres.`;
  return 'Valor no válido.';
}
