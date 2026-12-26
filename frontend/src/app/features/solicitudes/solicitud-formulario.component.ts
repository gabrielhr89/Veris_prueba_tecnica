import { Component, computed, inject, input, OnInit, output, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { mensajeDeError } from '../../core/api/error-api';
import { SolicitudService } from '../../core/api/solicitud.service';
import { Convenio, Solicitud } from '../../core/models/solicitud.model';
import { BotonComponent } from '../../shared/boton.component';
import { CampoComponent, Opcion } from '../../shared/campo.component';
import { MensajesService } from '../../shared/mensajes.service';
import { ModalComponent } from '../../shared/modal.component';
import { SpinnerComponent } from '../../shared/spinner.component';
import { correosValidos, errorDeRango, fechaValida, MAXIMO, separarCorreos } from '../../shared/validaciones';

/** Modal de crear (sin solicitud) y editar (con solicitud). */
@Component({
  selector: 'app-solicitud-formulario',
  imports: [ReactiveFormsModule, ModalComponent, CampoComponent, BotonComponent, SpinnerComponent],
  template: `
    <app-modal [titulo]="solicitud() ? 'Editar solicitud ' + solicitud()!.id : 'Nueva solicitud'"
               (cerrar)="cerrar.emit()">
      <form class="row g-3" [formGroup]="formulario" (ngSubmit)="guardar()">
        @if (error()) {
          <div class="col-12"><div class="alert alert-danger py-2 mb-0 small">{{ error() }}</div></div>
        }
        <app-campo class="col-12" etiqueta="Convenio" tipo="select" [opciones]="opciones()"
                   [control]="formulario.controls.convenioId" />
        <app-campo class="col-6" etiqueta="Fecha desde" tipo="date" [control]="formulario.controls.fechaDesde" />
        <app-campo class="col-6" etiqueta="Fecha hasta" tipo="date" [control]="formulario.controls.fechaHasta"
                   [errorExtra]="errorRango()" />
        <app-campo class="col-12" etiqueta="Destinatarios" tipo="textarea" ayuda="correo@ejemplo.test, otro@ejemplo.test"
                   [control]="formulario.controls.destinatarios" [maximo]="maximo.destinatarios" />
        <div class="col-12 d-flex justify-content-end gap-2">
          <app-boton variante="borde" (pulsar)="cerrar.emit()">Cancelar</app-boton>
          <app-boton tipo="submit" variante="acento" [cargando]="guardando()" textoCargando="Guardando…">
            Guardar
          </app-boton>
        </div>
      </form>
      @if (guardando()) {
        <app-spinner texto="Guardando…" [pantalla]="true" />
      }
    </app-modal>
  `,
})
export class SolicitudFormularioComponent implements OnInit {
  readonly maximo = MAXIMO;
  private api = inject(SolicitudService);
  private mensajes = inject(MensajesService);

  solicitud = input<Solicitud | null>(null);
  convenios = input.required<Convenio[]>();
  cerrar = output<void>();
  guardado = output<void>();

  readonly guardando = signal(false);
  readonly error = signal('');
  readonly opciones = computed<Opcion[]>(() => [
    { valor: null, texto: 'Seleccione…' },
    ...this.convenios().map(c => ({ valor: c.id, texto: c.nombre })),
  ]);

  readonly formulario = new FormGroup({
    convenioId: new FormControl<number | null>(null, Validators.required),
    fechaDesde: new FormControl('', { nonNullable: true, validators: [Validators.required, fechaValida] }),
    fechaHasta: new FormControl('', { nonNullable: true, validators: [Validators.required, fechaValida] }),
    destinatarios: new FormControl('', { nonNullable: true, validators: correosValidos }),
  });

  ngOnInit(): void {
    const s = this.solicitud();
    if (s) {
      this.formulario.setValue({
        convenioId: s.convenioId,
        fechaDesde: s.fechaDesde,
        fechaHasta: s.fechaHasta,
        destinatarios: s.destinatarios.join(', '),
      });
    }
  }

  errorRango(): string {
    const { fechaDesde, fechaHasta } = this.formulario.getRawValue();
    return errorDeRango(fechaDesde, fechaHasta);
  }

  guardar(): void {
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid || this.errorRango() || this.guardando()) return;

    const v = this.formulario.getRawValue();
    const entrada = {
      convenioId: v.convenioId!,
      fechaDesde: v.fechaDesde,
      fechaHasta: v.fechaHasta,
      destinatarios: separarCorreos(v.destinatarios),
    };
    const actual = this.solicitud();
    const peticion = actual ? this.api.editar(actual.id, entrada) : this.api.crear(entrada);

    this.guardando.set(true);
    this.error.set('');
    peticion.pipe(finalize(() => this.guardando.set(false))).subscribe({
      next: () => {
        this.mensajes.exito(actual ? 'Solicitud actualizada.' : 'Solicitud creada.');
        this.guardado.emit();
      },
      error: e => this.error.set(mensajeDeError(e)),
    });
  }
}
