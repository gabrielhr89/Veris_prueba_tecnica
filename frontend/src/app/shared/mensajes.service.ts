import { Injectable, signal } from '@angular/core';

export interface Confirmacion {
  titulo: string;
  mensaje: string;
  textoAceptar: string;
  pideMotivo?: boolean;
  responder: (respuesta: { aceptado: boolean; motivo: string }) => void;
}

export interface Aviso {
  id: number;
  texto: string;
  tipo: 'success' | 'danger';
}

/** Confirmaciones y avisos de toda la aplicación. */
@Injectable({ providedIn: 'root' })
export class MensajesService {
  readonly confirmacion = signal<Confirmacion | null>(null);
  readonly avisos = signal<Aviso[]>([]);
  private contador = 0;

  confirmar(opciones: Omit<Confirmacion, 'responder'>): Promise<{ aceptado: boolean; motivo: string }> {
    return new Promise(resolver => {
      this.confirmacion.set({
        ...opciones,
        responder: respuesta => {
          this.confirmacion.set(null);
          resolver(respuesta);
        },
      });
    });
  }

  exito(texto: string): void {
    this.agregar(texto, 'success');
  }

  error(texto: string): void {
    this.agregar(texto, 'danger');
  }

  private agregar(texto: string, tipo: Aviso['tipo']): void {
    const id = ++this.contador;
    this.avisos.update(lista => [...lista, { id, texto, tipo }]);
    setTimeout(() => this.avisos.update(lista => lista.filter(a => a.id !== id)), 5000);
  }
}
