create table usuario (
  username varchar(60) primary key,
  clave_hash varchar(100) not null,
  empresa_id int not null,
  correo varchar(120) not null,
  es_activo char(1) not null default 'S',
  creado_por varchar(60) not null default current_user,
  creado_en timestamptz not null default now(),
  actualizado_por varchar(60),
  actualizado_en timestamptz,
  constraint fk_usuario_estado foreign key (es_activo) references estado_usuario (codigo)
);

-- Usuarios ficticios: uno por empresa.
-- pgcrypto cifra la clave con BCrypt. La clave sale de la variable DEMO_PASSWORD (.env).
create extension if not exists pgcrypto;

\getenv clave DEMO_PASSWORD

insert into usuario (username, clave_hash, empresa_id, correo) values
  ('ana.demo',  crypt(:'clave', gen_salt('bf')), 1, 'ana@ejemplo.test'),
  ('luis.demo', crypt(:'clave', gen_salt('bf')), 2, 'luis@ejemplo.test');
