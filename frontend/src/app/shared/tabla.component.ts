import { NgTemplateOutlet } from '@angular/common';
import { Component, computed, contentChild, input, output, TemplateRef } from '@angular/core';
import { BotonComponent } from './boton.component';
import { SpinnerComponent } from './spinner.component';

export interface Columna<T> {
  titulo: string;
  valor: (fila: T) => string | number;
  /** Clase opcional del contenido, por ejemplo para pintar el estado. */
  clase?: (fila: T) => string;
}

/** Tabla densa con paginación en servidor y estados de carga, vacío y error. */
@Component({
  selector: 'app-tabla',
  imports: [NgTemplateOutlet, BotonComponent, SpinnerComponent],
  template: `
    @if (cargando()) {
      <app-spinner [texto]="textoCargando()" />
    } @else if (error()) {
      <div class="alert alert-danger m-3 d-flex justify-content-between align-items-center">
        {{ error() }}
        <app-boton variante="borde" (pulsar)="reintentar.emit()">Reintentar</app-boton>
      </div>
    } @else if (!filas().length) {
      <p class="text-center text-body-secondary py-4 mb-0">No hay resultados.</p>
    } @else {
      <table class="table table-sm table-hover align-middle mb-0 small">
        <thead class="table-light">
          <tr>
            @for (c of columnas(); track c.titulo) { <th>{{ c.titulo }}</th> }
            @if (acciones()) { <th class="text-end">Acciones</th> }
          </tr>
        </thead>
        <tbody>
          @for (fila of filas(); track $index) {
            <tr>
              @for (c of columnas(); track c.titulo) {
                <td class="text-break"><span [class]="c.clase?.(fila)">{{ c.valor(fila) }}</span></td>
              }
              @if (acciones(); as plantilla) {
                <td class="text-end text-nowrap">
                  <ng-container *ngTemplateOutlet="plantilla; context: { $implicit: fila }" />
                </td>
              }
            </tr>
          }
        </tbody>
      </table>
    }
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 p-2 border-top small">
      <span>{{ total() }} registros</span>
      <div class="d-flex align-items-center gap-2">
        <label for="tamanio">Por página</label>
        <select id="tamanio" class="form-select form-select-sm w-auto" (change)="cambiarTamanio($event)">
          @for (n of tamanios; track n) { <option [value]="n" [selected]="n === tamanio()">{{ n }}</option> }
        </select>
        <app-boton variante="borde" [deshabilitado]="cargando() || pagina() === 0"
                   (pulsar)="cambioPagina.emit(pagina() - 1)">Anterior</app-boton>
        <span>{{ pagina() + 1 }} de {{ paginas() }}</span>
        <app-boton variante="borde" [deshabilitado]="cargando() || pagina() + 1 >= paginas()"
                   (pulsar)="cambioPagina.emit(pagina() + 1)">Siguiente</app-boton>
      </div>
    </div>
  `,
})
export class TablaComponent<T> {
  columnas = input.required<Columna<T>[]>();
  filas = input.required<T[]>();
  total = input(0);
  pagina = input(0);
  tamanio = input(10);
  cargando = input(false);
  textoCargando = input('Cargando…');
  error = input('');
  cambioPagina = output<number>();
  cambioTamanio = output<number>();
  reintentar = output<void>();
  acciones = contentChild<TemplateRef<{ $implicit: T }>>(TemplateRef);

  readonly tamanios = [10, 20, 50];
  paginas = computed(() => Math.max(1, Math.ceil(this.total() / this.tamanio())));

  cambiarTamanio(evento: Event): void {
    this.cambioTamanio.emit(Number((evento.target as HTMLSelectElement).value));
  }
}
