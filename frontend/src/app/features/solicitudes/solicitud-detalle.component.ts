import { DatePipe } from '@angular/common';
import { Component, inject, input, OnInit, output, signal } from '@angular/core';
import { mensajeDeError } from '../../core/api/error-api';
import { SolicitudService } from '../../core/api/solicitud.service';
import { SolicitudDetalle } from '../../core/models/solicitud.model';
import { ModalComponent } from '../../shared/modal.component';
import { SpinnerComponent } from '../../shared/spinner.component';

@Component({
  selector: 'app-solicitud-detalle',
  imports: [ModalComponent, SpinnerComponent, DatePipe],
  template: `
    <app-modal [titulo]="'Solicitud ' + id()" (cerrar)="cerrar.emit()">
      @if (detalle(); as d) {
        <p class="small mb-2">
          <strong>{{ d.convenioNombre }}</strong> · {{ d.fechaDesde }} a {{ d.fechaHasta }}<br />
          {{ d.destinatarios.join(', ') }}
          @if (d.motivoAnulacion) { <br />Motivo de anulación: {{ d.motivoAnulacion }} }
        </p>
        <table class="table table-sm small mb-0">
          <thead><tr><th>Fecha</th><th>Estado</th><th>Usuario</th><th>Observación</th></tr></thead>
          <tbody>
            @for (h of d.historial; track $index) {
              <tr>
                <td>{{ h.fecha | date: 'dd/MM/yyyy HH:mm' }}</td>
                <td>{{ h.estadoNombre }}</td>
                <td>{{ h.usuario }}</td>
                <td class="text-break">{{ h.observacion }}</td>
              </tr>
            }
          </tbody>
        </table>
      } @else if (error()) {
        <div class="alert alert-danger mb-0">{{ error() }}</div>
      } @else {
        <app-spinner texto="Cargando detalle…" />
      }
    </app-modal>
  `,
})
export class SolicitudDetalleComponent implements OnInit {
  private api = inject(SolicitudService);
  id = input.required<number>();
  cerrar = output<void>();
  readonly detalle = signal<SolicitudDetalle | null>(null);
  readonly error = signal('');

  ngOnInit(): void {
    this.api.detalle(this.id()).subscribe({
      next: d => this.detalle.set(d),
      error: e => this.error.set(mensajeDeError(e)),
    });
  }
}
