create table estado_convenio (
  codigo char(1) primary key,
  nombre varchar(40) not null,
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz
);

create table estado_orden (
  codigo varchar(3) primary key,
  nombre varchar(40) not null,
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz
);

create table estado_solicitud (
  codigo varchar(3) primary key,
  nombre varchar(40) not null,
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz
);

create table estado_usuario (
  codigo char(1) primary key,
  nombre varchar(40) not null,
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz
);

insert into estado_usuario (codigo, nombre) values
  ('S', 'Activo'), ('N', 'Inactivo');

insert into estado_convenio (codigo, nombre) values
  ('S', 'Activo'), ('N', 'Inactivo');

insert into estado_orden (codigo, nombre) values
  ('PEN', 'Pendiente'), ('FAC', 'Facturada'), ('ANU', 'Anulada');

insert into estado_solicitud (codigo, nombre) values
  ('ING', 'Ingresada'), ('PRO', 'En proceso'), ('GEN', 'Generada'),
  ('ERR', 'Error'), ('ANU', 'Anulada');