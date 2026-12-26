-- Toma una solicitud para procesarla. Solo un proceso lo consigue.
-- Devuelve true si la tomó; false si otro la tiene o si no está disponible.
-- También retoma una que quedó en PRO porque el trabajador se cayó.
drop function if exists tomar_solicitud(bigint, varchar);

create or replace function tomar_solicitud(p_solicitud_id bigint, p_usuario varchar,
  p_abandono interval default interval '50 seconds')
returns boolean
language plpgsql
as $$
declare
  v_estado varchar(3);
begin
  -- "for update" bloquea la fila. "skip locked": si otro ya la bloqueó, no espera.
  select estado into v_estado
  from solicitud_reporte
  where id = p_solicitud_id
    and (estado in ('ING', 'ERR')
         or (estado = 'PRO' and actualizado_en < now() - p_abandono))
  for update skip locked;

  if not found then
    return false;
  end if;

  update solicitud_reporte
  set estado = 'PRO',
      actualizado_por = p_usuario,
      actualizado_en = now()
  where id = p_solicitud_id;

  insert into solicitud_historial (solicitud_id, estado_anterior, estado_nuevo, usuario, observacion)
  values (p_solicitud_id, v_estado, 'PRO', p_usuario, 'Tomada para generar');

  return true;
end;
$$;
