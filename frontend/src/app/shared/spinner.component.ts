import { Component, input } from '@angular/core';

@Component({
  selector: 'app-spinner',
  template: `
    <div class="d-flex justify-content-center align-items-center gap-2 py-4" [class.pantalla]="pantalla()" role="status">
      <span class="spinner-border spinner-border-sm text-primary" aria-hidden="true"></span>
      <span>{{ texto() }}</span>
    </div>
  `,
  // pantalla: cubre toda la ventana y bloquea los clics mientras dura la operación.
  styles: `.pantalla { position: fixed; inset: 0; z-index: 1070; background: rgb(255 255 255 / .75); }`,
})
export class SpinnerComponent {
  texto = input('Cargando…');
  pantalla = input(false);
}
