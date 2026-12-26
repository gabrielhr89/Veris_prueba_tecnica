create table solicitud_reporte (
  id bigserial primary key,
  empresa_id int not null,
  convenio_id int,
  fecha_desde date not null,
  fecha_hasta date not null,
  destinatarios text[] not null,
  estado varchar(3) not null default 'ING',
  motivo_anulacion varchar(250),
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz,
  constraint fk_solicitud_estado foreign key (estado) references estado_solicitud (codigo),
  constraint fk_solicitud_convenio foreign key (convenio_id, empresa_id) references convenio (id, empresa_id),
  constraint ck_solicitud_rango check (fecha_hasta >= fecha_desde
    and fecha_hasta <= fecha_desde + interval '3 months'),
  constraint ck_solicitud_destinatarios check (cardinality(destinatarios) > 0),
  constraint ck_solicitud_motivo check (estado <> 'ANU' or motivo_anulacion is not null)
);

create table solicitud_historial (
  id bigserial primary key,
  solicitud_id bigint not null references solicitud_reporte (id),
  estado_anterior varchar(3) references estado_solicitud (codigo),
  estado_nuevo varchar(3) not null references estado_solicitud (codigo),
  usuario varchar(60) not null,
  fecha timestamptz not null default now(),
  observacion varchar(500)
);

create table solicitud_detalle (
  solicitud_id bigint not null references solicitud_reporte (id),
  orden_id bigint not null references orden (id),
  convenio_id int not null references convenio (id),
  fecha_orden date not null,
  paciente varchar(120) not null,
  valor numeric(12,2) not null,
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz,
  primary key (solicitud_id, orden_id)
);