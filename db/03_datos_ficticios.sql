insert into convenio (empresa_id, nombre, es_activo)
select case when g <= 5 then 1 else 2 end,
       'Convenio ficticio ' || g,
       case when g in (5, 10) then 'N' else 'S' end
from generate_series(1, 10) g;

insert into orden (convenio_id, fecha_orden, paciente, estado, valor)
select c.ids[1 + floor(random() * cardinality(c.ids))::int],
       current_date - floor(random() * 730)::int,
       'Paciente ficticio ' || g,
       case when r < 0.30 then 'PEN' when r < 0.95 then 'FAC' else 'ANU' end,
       round((10 + random() * 490)::numeric, 2)
from (select g, random() as r from generate_series(1, 250000) g) s
cross join (select array_agg(id) as ids from convenio) c;