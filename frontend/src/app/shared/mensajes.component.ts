import { Component, effect, inject } from '@angular/core';
import { FormControl, Validators } from '@angular/forms';
import { BotonComponent } from './boton.component';
import { CampoComponent } from './campo.component';
import { MensajesService } from './mensajes.service';
import { ModalComponent } from './modal.component';
import { MAXIMO, noSoloEspacios } from './validaciones';

@Component({
  selector: 'app-mensajes',
  imports: [ModalComponent, CampoComponent, BotonComponent],
  template: `
    @if (servicio.confirmacion(); as c) {
      <app-modal [titulo]="c.titulo" (cerrar)="responder(false)">
        <p>{{ c.mensaje }}</p>
        @if (c.pideMotivo) {
          <app-campo etiqueta="Motivo" tipo="textarea" [control]="motivo" [maximo]="maximo" />
        }
        <div class="d-flex justify-content-end gap-2 mt-3">
          <app-boton variante="borde" (pulsar)="responder(false)">Cancelar</app-boton>
          <app-boton variante="acento" (pulsar)="responder(true)">{{ c.textoAceptar }}</app-boton>
        </div>
      </app-modal>
    }
    <div class="position-fixed top-0 end-0 p-3 avisos" aria-live="polite">
      @for (aviso of servicio.avisos(); track aviso.id) {
        <div class="alert alert-{{ aviso.tipo }} shadow-sm py-2 mb-2">{{ aviso.texto }}</div>
      }
    </div>
  `,
  styles: `.avisos { z-index: 1080; }`,
})
export class MensajesComponent {
  readonly maximo = MAXIMO.motivo;
  readonly servicio = inject(MensajesService);
  readonly motivo = new FormControl('', {
    nonNullable: true,
    validators: [noSoloEspacios, Validators.maxLength(MAXIMO.motivo)],
  });

  constructor() {
    effect(() => {
      if (this.servicio.confirmacion()) this.motivo.reset();
    });
  }

  responder(aceptado: boolean): void {
    const confirmacion = this.servicio.confirmacion();
    if (!confirmacion) return;
    if (aceptado && confirmacion.pideMotivo && this.motivo.invalid) {
      this.motivo.markAsTouched();
      return;
    }
    confirmacion.responder({ aceptado, motivo: this.motivo.value.trim() });
  }
}
