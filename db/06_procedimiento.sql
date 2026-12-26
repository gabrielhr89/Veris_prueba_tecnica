-- Genera el detalle de una solicitud a partir de sus filtros.
-- Se puede ejecutar varias veces: no duplica filas.
create or replace procedure generar_detalle(p_solicitud_id bigint)
language plpgsql
as $$
declare
  v_solicitud solicitud_reporte%rowtype;  -- una fila completa de la tabla
begin
  -- "for update" bloquea la solicitud hasta terminar, para que otro proceso espere.
  select * into v_solicitud
  from solicitud_reporte
  where id = p_solicitud_id
  for update;

  if not found then
    raise exception 'La solicitud % no existe', p_solicitud_id;
  end if;

  -- Una solicitud anulada no genera nada.
  if v_solicitud.estado = 'ANU' then
    return;
  end if;

  -- Se rehace el detalle: si se editaron los filtros, no quedan órdenes del anterior.
  delete from solicitud_detalle where solicitud_id = v_solicitud.id;

  insert into solicitud_detalle (solicitud_id, orden_id, convenio_id, fecha_orden, paciente, valor)
  select v_solicitud.id, o.id, o.convenio_id, o.fecha_orden, o.paciente, o.valor
  from orden o
  join convenio c on c.id = o.convenio_id
  where c.empresa_id = v_solicitud.empresa_id
    and (v_solicitud.convenio_id is null or o.convenio_id = v_solicitud.convenio_id)
    and o.fecha_orden >= v_solicitud.fecha_desde and o.fecha_orden < v_solicitud.fecha_hasta
    and o.estado = 'PEN';  -- el reporte es de órdenes pendientes por facturar
end;
$$;
