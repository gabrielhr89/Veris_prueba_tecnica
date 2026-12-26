import { AfterViewInit, Component, ElementRef, input, output, viewChild } from '@angular/core';

/** Modal sobre <dialog>. Se abre al crearse: el padre lo muestra u oculta con @if. */
@Component({
  selector: 'app-modal',
  template: `
    <dialog #dialogo class="card border-0 shadow p-0" (cancel)="$event.preventDefault(); cerrar.emit()">
      <div class="card-header d-flex justify-content-between align-items-center">
        <strong>{{ titulo() }}</strong>
        <button type="button" class="btn-close" aria-label="Cerrar" (click)="cerrar.emit()"></button>
      </div>
      <div class="card-body"><ng-content /></div>
    </dialog>
  `,
  styles: `
    dialog { width: min(560px, 95vw); margin: auto; }
    dialog::backdrop { background: rgb(0 0 0 / .5); }
  `,
})
export class ModalComponent implements AfterViewInit {
  titulo = input.required<string>();
  cerrar = output<void>();
  private dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  ngAfterViewInit(): void {
    this.dialogo().nativeElement.showModal();
  }
}
