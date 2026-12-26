-- Índice para la consulta resumen.
-- Parcial: solo las órdenes pendientes. "include (valor)" evita ir a la tabla a buscarlo.
create index idx_orden_pendiente
  on orden (convenio_id, fecha_orden)
  include (valor)
  where estado = 'PEN';

-- Actualiza las estadísticas para que PostgreSQL use bien el índice.
vacuum analyze orden;
