import { Component, input } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { IconDirective } from '@coreui/icons-angular';
import { FECHA_MAXIMA, FECHA_MINIMA, mensajeError } from './validaciones';

export interface Opcion {
  valor: string | number | null;
  texto: string;
}

/** Caracteres que se eliminan mientras se escribe o al pegar. */
const NO_PERMITIDOS = {
  numero: /[^0-9]/g,
  usuario: /[^A-Za-z0-9._-]/g,
};

let siguienteId = 0;

/** Input, select o área de texto con su etiqueta y su error debajo. */
@Component({
  selector: 'app-campo',
  imports: [ReactiveFormsModule, IconDirective],
  template: `
    <label class="form-label mb-1 small fw-semibold" [for]="id">{{ etiqueta() }}</label>
    @switch (tipo()) {
      @case ('select') {
        <select class="form-select form-select-sm" [id]="id" [formControl]="control()" [class.is-invalid]="error()">
          @for (o of opciones(); track o.valor) {
            <option [ngValue]="o.valor">{{ o.texto }}</option>
          }
        </select>
      }
      @case ('textarea') {
        <textarea class="form-control form-control-sm" rows="3" [id]="id" [formControl]="control()"
                  [class.is-invalid]="error()" [placeholder]="ayuda()" [attr.maxlength]="maximo()"></textarea>
      }
      @default {
        <div [class.input-group]="icono()">
        @if (icono()) {
          <span class="input-group-text"><svg cIcon [name]="icono()"></svg></span>
        }
        <input class="form-control form-control-sm" [id]="id" [type]="tipo() === 'numero' ? 'text' : tipo()"
               [formControl]="control()" [class.is-invalid]="error()" [placeholder]="ayuda()"
               [autocomplete]="autocompletar()" [attr.maxlength]="maximo()"
               [attr.inputmode]="tipo() === 'numero' ? 'numeric' : null"
               [attr.min]="tipo() === 'date' ? fechaMinima : null"
               [attr.max]="tipo() === 'date' ? fechaMaxima : null" (input)="filtrar($event)" />
        </div>
      }
    }
    @if (error()) {
      <div class="invalid-feedback d-block">{{ error() }}</div>
    }
  `,
})
export class CampoComponent {
  readonly id = `campo-${++siguienteId}`;
  etiqueta = input.required<string>();
  control = input.required<FormControl<any>>();
  tipo = input<'text' | 'numero' | 'date' | 'password' | 'select' | 'textarea'>('text');
  maximo = input<number | null>(null);
  /** Limita lo que se puede escribir. Con tipo="numero" ya se aplica solo. */
  filtro = input<keyof typeof NO_PERMITIDOS | null>(null);
  readonly fechaMinima = FECHA_MINIMA;
  readonly fechaMaxima = FECHA_MAXIMA;
  opciones = input<Opcion[]>([]);
  ayuda = input('');
  icono = input('');
  autocompletar = input('off');
  /** Para validaciones entre campos, como el rango de fechas. */
  errorExtra = input('');

  filtrar(evento: Event): void {
    const filtro = this.tipo() === 'numero' ? 'numero' : this.filtro();
    if (!filtro) return;
    const entrada = evento.target as HTMLInputElement;
    const limpio = entrada.value.replace(NO_PERMITIDOS[filtro], '');
    if (limpio !== entrada.value) this.control().setValue(limpio);
  }

  error(): string {
    const control = this.control();
    if (!control.touched) return '';
    return mensajeError(control.errors) || this.errorExtra();
  }
}
