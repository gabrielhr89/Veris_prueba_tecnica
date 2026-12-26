/**
 * Lectura tolerante de lo que llega del backend.
 * Ignora mayúsculas y guiones bajos (fecha_desde = fechaDesde = FechaDesde)
 * y admite nombres alternativos. Si el campo no aparece, devuelve un valor seguro.
 */
type Objeto = Record<string, unknown>;

const normalizar = (clave: string) => clave.replace(/_/g, '').toLowerCase();

export function esObjeto(valor: unknown): valor is Objeto {
  return typeof valor === 'object' && valor !== null && !Array.isArray(valor);
}

export function leer(origen: unknown, ...nombres: string[]): unknown {
  if (!esObjeto(origen)) return undefined;
  const claves = Object.keys(origen);
  for (const nombre of nombres) {
    const clave = claves.find(c => normalizar(c) === normalizar(nombre));
    if (clave !== undefined && origen[clave] !== null) return origen[clave];
  }
  // Solo el nombre del campo, nunca los datos.
  console.warn(`Campo no encontrado en la respuesta: ${nombres[0]}`);
  return undefined;
}

export const texto = (valor: unknown, defecto = ''): string =>
  typeof valor === 'string' || typeof valor === 'number' ? String(valor) : defecto;

export const numero = (valor: unknown, defecto = 0): number =>
  valor !== undefined && valor !== '' && Number.isFinite(Number(valor)) ? Number(valor) : defecto;

export const lista = (valor: unknown): unknown[] => (Array.isArray(valor) ? valor : []);
