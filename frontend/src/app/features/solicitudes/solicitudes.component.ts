import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { mensajeDeError } from '../../core/api/error-api';
import { SolicitudService } from '../../core/api/solicitud.service';
import { Convenio, Estado, Filtros, Solicitud } from '../../core/models/solicitud.model';
import { BotonComponent } from '../../shared/boton.component';
import { CampoComponent, Opcion } from '../../shared/campo.component';
import { MensajesService } from '../../shared/mensajes.service';
import { SpinnerComponent } from '../../shared/spinner.component';
import { fechaValida } from '../../shared/validaciones';
import { Columna, TablaComponent } from '../../shared/tabla.component';
import { SolicitudDetalleComponent } from './solicitud-detalle.component';
import { SolicitudFormularioComponent } from './solicitud-formulario.component';

/** Solo el color de cada estado; el nombre viene de la base. */
const CLASE_ESTADO: Record<string, string> = {
  ING: 'badge text-bg-secondary',
  PRO: 'badge text-bg-warning',
  GEN: 'badge text-bg-success',
  ERR: 'badge text-bg-danger',
  ANU: 'badge text-bg-dark',
};

@Component({
  selector: 'app-solicitudes',
  imports: [
    ReactiveFormsModule, CampoComponent, BotonComponent, TablaComponent,
    SpinnerComponent, SolicitudFormularioComponent, SolicitudDetalleComponent,
  ],
  templateUrl: './solicitudes.component.html',
})
export class SolicitudesComponent implements OnInit {
  private api = inject(SolicitudService);
  private mensajes = inject(MensajesService);
  private destruir = inject(DestroyRef);

  readonly filtros = new FormGroup({
    fechaDesde: new FormControl('', { nonNullable: true, validators: fechaValida }),
    fechaHasta: new FormControl('', { nonNullable: true, validators: fechaValida }),
    convenioId: new FormControl<number | null>(null),
    estado: new FormControl('', { nonNullable: true }),
  });
  /** Filtros ya consultados: paginar no toma cambios que aún no se han enviado. */
  private aplicados: Filtros = this.filtros.getRawValue();

  readonly filas = signal<Solicitud[]>([]);
  readonly total = signal(0);
  readonly pagina = signal(0);
  readonly tamanio = signal(10);
  readonly cargando = signal(false);
  readonly error = signal('');
  /** Texto del spinner de pantalla completa; vacío si no hay nada en curso. */
  readonly procesando = signal('');
  /** Ids con una acción en curso, para no enviarla dos veces. */
  readonly ocupadas = signal<number[]>([]);

  readonly convenios = signal<Convenio[]>([]);
  readonly opcionesConvenio = computed<Opcion[]>(() => [
    { valor: null, texto: 'Todos' },
    ...this.convenios().map(c => ({ valor: c.id, texto: c.nombre })),
  ]);
  readonly estados = signal<Estado[]>([]);
  readonly opcionesEstado = computed<Opcion[]>(() => [
    { valor: '', texto: 'Todos' },
    ...this.estados().map(e => ({ valor: e.codigo, texto: e.nombre })),
  ]);

  readonly formulario = signal<{ solicitud: Solicitud | null } | null>(null);
  readonly detalleId = signal<number | null>(null);

  readonly columnas: Columna<Solicitud>[] = [
    { titulo: 'N.º', valor: s => s.id },
    { titulo: 'Convenio', valor: s => s.convenioNombre },
    { titulo: 'Desde', valor: s => s.fechaDesde },
    { titulo: 'Hasta', valor: s => s.fechaHasta },
    { titulo: 'Destinatarios', valor: s => s.destinatarios.join(', ') },
    { titulo: 'Creada', valor: s => s.creadoEn.slice(0, 10) },
    { titulo: 'Estado', valor: s => s.estadoNombre, clase: s => CLASE_ESTADO[s.estado] ?? 'badge text-bg-light' },
  ];

  private consulta?: Subscription;
  private refresco?: ReturnType<typeof setTimeout>;
  /** Tras "Generar" se consulta unos segundos, hasta que el trabajador la tome. */
  private vigilarHasta = 0;

  constructor() {
    this.destruir.onDestroy(() => clearTimeout(this.refresco));
  }

  ngOnInit(): void {
    this.api.convenios().pipe(takeUntilDestroyed(this.destruir)).subscribe({
      next: c => this.convenios.set(c),
      error: e => this.mensajes.error(mensajeDeError(e)),
    });
    this.api.estados().pipe(takeUntilDestroyed(this.destruir)).subscribe({
      next: e => this.estados.set(e),
      error: e => this.mensajes.error(mensajeDeError(e)),
    });
    this.cargar();
  }

  errorFiltroFechas(): string {
    const { fechaDesde, fechaHasta } = this.filtros.getRawValue();
    return fechaDesde && fechaHasta && fechaHasta < fechaDesde ? 'Menor que la fecha desde.' : '';
  }

  consultar(): void {
    this.filtros.markAllAsTouched();
    if (this.filtros.invalid || this.errorFiltroFechas()) return;
    this.aplicados = this.filtros.getRawValue();
    this.pagina.set(0);
    this.cargar(false, true);
  }

  limpiar(): void {
    this.filtros.reset();
    this.consultar();
  }

  irAPagina(pagina: number): void {
    this.pagina.set(pagina);
    this.cargar();
  }

  cambiarTamanio(tamanio: number): void {
    this.tamanio.set(tamanio);
    this.cargar();
  }

  /**
   * silencioso: refresca los estados sin mostrar el spinner.
   * avisar: muestra el mensaje, solo cuando el usuario pide la consulta.
   */
  cargar(silencioso = false, avisar = false): void {
    clearTimeout(this.refresco);
    this.consulta?.unsubscribe();
    if (!silencioso) {
      this.cargando.set(true);
      this.error.set('');
    }
    this.consulta = this.api.consultar(this.aplicados, this.pagina(), this.tamanio())
      .pipe(takeUntilDestroyed(this.destruir))
      .subscribe({
        next: r => {
          this.filas.set(r.items);
          this.total.set(r.total);
          this.cargando.set(false);
          if (avisar) {
            this.mensajes.exito(r.total ? `Consulta exitosa: ${r.total} registros.` : 'Consulta exitosa: sin resultados.');
          }
          // Mientras haya algo en proceso, se vuelve a consultar.
          if (r.items.some(s => s.estado === 'PRO') || Date.now() < this.vigilarHasta) {
            this.refresco = setTimeout(() => this.cargar(true), 3000);
          }
        },
        error: e => {
          this.cargando.set(false);
          this.error.set(mensajeDeError(e));
        },
      });
  }

  guardado(): void {
    this.formulario.set(null);
    this.cargar();
  }

  editable(s: Solicitud): boolean {
    return s.estado === 'ING' || s.estado === 'ERR';
  }

  anulable(s: Solicitud): boolean {
    return s.estado === 'ING' || s.estado === 'ERR' || s.estado === 'GEN';
  }

  async anular(s: Solicitud): Promise<void> {
    const { aceptado, motivo } = await this.mensajes.confirmar({
      titulo: `Anular solicitud ${s.id}`,
      mensaje: 'La solicitud quedará anulada y no se podrá reactivar.',
      textoAceptar: 'Anular',
      pideMotivo: true,
    });
    if (aceptado) this.ejecutar(s.id, this.api.anular(s.id, motivo), 'Anulando…', 'Solicitud anulada.');
  }

  generar(s: Solicitud): void {
    this.vigilarHasta = Date.now() + 15000;
    this.ejecutar(s.id, this.api.generar(s.id), 'Enviando a generar…', 'Reporte en proceso de generación.');
  }

  descargar(s: Solicitud): void {
    this.api.descargar(s.id).subscribe({
      next: archivo => {
        const enlace = document.createElement('a');
        enlace.href = URL.createObjectURL(archivo);
        enlace.download = `solicitud-${s.id}.csv`;
        enlace.click();
        URL.revokeObjectURL(enlace.href);
      },
      error: () => this.mensajes.error('No se pudo descargar. El archivo puede haber caducado.'),
    });
  }

  private ejecutar(id: number, peticion: ReturnType<SolicitudService['generar']>, texto: string, exito: string): void {
    if (this.ocupadas().includes(id)) return;
    this.ocupadas.update(ids => [...ids, id]);
    this.procesando.set(texto);
    const liberar = () => {
      this.ocupadas.update(ids => ids.filter(i => i !== id));
      this.procesando.set('');
    };
    peticion.subscribe({
      next: () => {
        liberar();
        this.mensajes.exito(exito);
        this.cargar(true);
      },
      error: e => {
        liberar();
        this.mensajes.error(mensajeDeError(e));
        this.cargar(true);
      },
    });
  }
}
