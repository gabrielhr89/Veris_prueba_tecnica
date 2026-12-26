-- Correo sin duplicados y solicitud automática de fin de mes.

-- Cuándo se envió el correo: si ya tiene fecha, no se vuelve a enviar.
alter table solicitud_reporte
  add column correo_enviado_en timestamptz,
  add column automatica boolean not null default false;

-- Solo una solicitud automática por empresa y mes.
create unique index uq_solicitud_mensual on solicitud_reporte (empresa_id, fecha_desde) where automatica;

-- A quién se avisa el reporte mensual de cada empresa (datos ficticios).
create table destinatario_mensual (
  empresa_id int primary key,
  destinatarios text[] not null check (cardinality(destinatarios) > 0)
);

insert into destinatario_mensual values
  (1, '{facturacion@empresa-uno.test}'),
  (2, '{facturacion@empresa-dos.test}');

-- Crea las solicitudes del mes y devuelve las que faltan por procesar.
create or replace function crear_solicitudes_mensuales(p_desde date, p_hasta date)
returns setof bigint
language plpgsql
as $$
begin
  with nuevas as (
    insert into solicitud_reporte (empresa_id, fecha_desde, fecha_hasta, destinatarios, creado_por, automatica)
    select empresa_id, p_desde, p_hasta, destinatarios, 'sistema', true
    from destinatario_mensual
    on conflict (empresa_id, fecha_desde) where automatica do nothing
    returning id
  )
  insert into solicitud_historial (solicitud_id, estado_nuevo, usuario, observacion)
  select id, 'ING', 'sistema', 'Solicitud automática de fin de mes' from nuevas;

  return query
    select id from solicitud_reporte
    where automatica and fecha_desde = p_desde and estado = 'ING';
end;
$$;
