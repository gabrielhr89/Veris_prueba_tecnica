create table convenio (
  id serial primary key,
  empresa_id int not null,
  nombre varchar(120) not null,
  es_activo char(1) not null default 'S',
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz,
  constraint fk_convenio_activo foreign key (es_activo) references estado_convenio (codigo),
  constraint uq_convenio_nombre unique (empresa_id, nombre),
  constraint uq_convenio_empresa unique (id, empresa_id)
);

create table orden (
  id bigserial primary key,
  convenio_id int not null,
  fecha_orden date not null,
  paciente varchar(120) not null,
  estado varchar(3) not null,
  valor numeric(12,2) not null,
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz,
  constraint fk_orden_convenio foreign key (convenio_id) references convenio (id),
  constraint fk_orden_estado foreign key (estado) references estado_orden (codigo),
  constraint ck_orden_valor check (valor >= 0)
);