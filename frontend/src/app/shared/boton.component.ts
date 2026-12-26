import { Component, computed, input, output } from '@angular/core';

/** Botón global. Mientras está cargando queda deshabilitado: evita el doble envío. */
@Component({
  selector: 'app-boton',
  template: `
    <button [type]="tipo()" [class]="clases()" [disabled]="cargando() || deshabilitado()" (click)="pulsar.emit()">
      @if (cargando()) {
        <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>{{ textoCargando() }}
      } @else {
        <ng-content />
      }
    </button>
  `,
})
export class BotonComponent {
  tipo = input<'button' | 'submit'>('button');
  variante = input<'primario' | 'acento' | 'borde' | 'peligro'>('primario');
  cargando = input(false);
  textoCargando = input('Espere…');
  deshabilitado = input(false);
  pulsar = output<void>();

  clases = computed(() => {
    const estilos = {
      primario: 'btn-primary',
      acento: 'btn-acento',
      borde: 'btn-outline-primary',
      peligro: 'btn-outline-danger',
    };
    return `btn btn-sm text-nowrap ${estilos[this.variante()]}`;
  });
}
