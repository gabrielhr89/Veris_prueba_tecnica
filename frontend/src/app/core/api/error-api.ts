import { HttpErrorResponse } from '@angular/common/http';
import { esObjeto } from '../models/lectura';

/** Convierte cualquier fallo en un mensaje apto para el usuario, sin detalles técnicos. */
export function mensajeDeError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'No se pudo conectar con el servidor.';
    if (error.status >= 500) return 'El servidor tuvo un problema. Intente más tarde.';
    const cuerpo: unknown = error.error;
    if (esObjeto(cuerpo) && typeof cuerpo['mensaje'] === 'string') return cuerpo['mensaje'];
  }
  return 'No se pudo completar la operación.';
}
