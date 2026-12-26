import { leer, lista, numero, texto } from './lectura';

/** Un estado del catálogo. La lista y los nombres vienen de la base. */
export interface Estado {
  codigo: string;
  nombre: string;
}

export interface Convenio {
  id: number;
  nombre: string;
}

export interface Solicitud {
  id: number;
  convenioId: number;
  convenioNombre: string;
  fechaDesde: string;
  fechaHasta: string;
  destinatarios: string[];
  estado: string;
  estadoNombre: string;
  motivoAnulacion: string;
  creadoEn: string;
  creadoPor: string;
}

export interface Historial {
  estadoNuevo: string;
  estadoNombre: string;
  usuario: string;
  fecha: string;
  observacion: string;
}

export interface SolicitudDetalle extends Solicitud {
  historial: Historial[];
}

export interface Pagina<T> {
  items: T[];
  total: number;
}

export interface Filtros {
  fechaDesde: string;
  fechaHasta: string;
  convenioId: number | null;
  estado: string;
}

/** Lo que se envía al crear o editar. La empresa y el usuario NO van: salen del token. */
export interface SolicitudEntrada {
  convenioId: number;
  fechaDesde: string;
  fechaHasta: string;
  destinatarios: string[];
}

export function aEstado(dto: unknown): Estado | null {
  const codigo = texto(leer(dto, 'codigo', 'estado'));
  return codigo ? { codigo, nombre: texto(leer(dto, 'nombre', 'estadoNombre'), codigo) } : null;
}

export function aConvenio(dto: unknown): Convenio | null {
  const id = numero(leer(dto, 'id', 'convenioId'));
  return id ? { id, nombre: texto(leer(dto, 'nombre', 'convenioNombre'), `Convenio ${id}`) } : null;
}

/** Devuelve null si ni siquiera hay id: una fila así no se puede usar. */
export function aSolicitud(dto: unknown): Solicitud | null {
  const id = numero(leer(dto, 'id', 'solicitudId'));
  if (!id) return null;
  const convenioId = numero(leer(dto, 'convenioId', 'idConvenio'));
  return {
    id,
    convenioId,
    convenioNombre: texto(leer(dto, 'convenioNombre', 'nombreConvenio'), `Convenio ${convenioId}`),
    fechaDesde: texto(leer(dto, 'fechaDesde', 'desde')),
    fechaHasta: texto(leer(dto, 'fechaHasta', 'hasta')),
    destinatarios: lista(leer(dto, 'destinatarios', 'correos')).map(c => texto(c)),
    estado: texto(leer(dto, 'estado', 'codigoEstado')),
    estadoNombre: texto(leer(dto, 'estadoNombre', 'nombreEstado')),
    // Es opcional: solo existe en las anuladas.
    motivoAnulacion: texto((dto as Record<string, unknown>)['motivoAnulacion']),
    creadoEn: texto(leer(dto, 'creadoEn', 'fechaCreacion')),
    creadoPor: texto(leer(dto, 'creadoPor', 'usuario')),
  };
}

export function aDetalle(dto: unknown): SolicitudDetalle | null {
  const solicitud = aSolicitud(dto);
  if (!solicitud) return null;
  const historial = lista(leer(dto, 'historial')).map(h => ({
    estadoNuevo: texto(leer(h, 'estadoNuevo', 'estado')),
    estadoNombre: texto(leer(h, 'estadoNombre', 'nombreEstado')),
    usuario: texto(leer(h, 'usuario', 'creadoPor')),
    fecha: texto(leer(h, 'fecha', 'creadoEn')),
    observacion: texto((h as Record<string, unknown>)['observacion']),
  }));
  return { ...solicitud, historial };
}

export function aPagina(dto: unknown): Pagina<Solicitud> {
  const items = lista(leer(dto, 'items', 'content', 'datos'))
    .map(aSolicitud)
    .filter((s): s is Solicitud => s !== null);
  return { items, total: numero(leer(dto, 'total', 'totalElements'), items.length) };
}
