-- Resumen de órdenes pendientes por convenio y mes:
-- cantidad, valor y antigüedad promedio en días.
-- Los filtros van en variables de psql; se cambian aquí sin tocar la consulta.
\set empresa 1
\set meses 6

select c.nombre                                       as convenio,
       to_char(date_trunc('month', o.fecha_orden), 'YYYY-MM') as mes,
       count(*)                                       as cantidad,
       sum(o.valor)                                   as valor,
       round(avg(current_date - o.fecha_orden), 1)    as antiguedad_promedio_dias
from orden o
join convenio c on c.id = o.convenio_id
where c.empresa_id = :empresa
  and o.fecha_orden >= current_date - make_interval(months => :meses)
group by c.nombre, date_trunc('month', o.fecha_orden)
order by c.nombre, mes;
