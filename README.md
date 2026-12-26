# Solicitudes de reporte

Prueba técnica full stack. Se piden reportes de órdenes pendientes y llegan avisados por correo.
Todos los datos son inventados.

## Qué se necesita
- Docker Desktop
- Node 22
- Java 21 y VS Code con la extensión "Extension Pack for Java"

## Cómo levantarlo

### 1. Claves
Crear un archivo `.env` en la carpeta principal:

```
POSTGRES_PASSWORD=una_clave
DEMO_PASSWORD=clave_de_los_usuarios_de_prueba
JWT_SECRET=un_texto_largo_de_32_caracteres_o_mas
```

### 2. Base de datos y servicios
En la carpeta principal:

```
docker compose up -d
```

Levanta la base (PostgreSQL), la cola, el almacén de archivos y el correo de prueba.
La primera vez crea las tablas y carga los datos solo, con los scripts de `db/` en orden.

### 3. Backend
Abrir la carpeta `backend` en VS Code y dar **Run** en `App.java`.
Queda en http://localhost:8080

### 4. Pantalla
```
cd frontend
npm install
npm start
```

Abrir http://localhost:4200

## Cómo probarlo
1. Entrar con `ana.demo` (empresa 1) o `luis.demo` (empresa 2). La clave es la de `DEMO_PASSWORD`.
2. Crear una solicitud y pulsar **Generar**. En unos segundos pasa a **Generada**.
3. Ver el correo en http://localhost:8025 (no sale a internet).
4. Pulsar **Descargar** para bajar el archivo.

## Qué hay en cada carpeta
- `db/`: scripts de la base. `06` es el procedimiento, `07` la consulta resumen, `08` el índice y
  `09` evita que dos procesos tomen la misma solicitud.
- `backend/`: Java 21 y Spring Boot, separado en API, BO y DAO.
- `frontend/`: Angular 20 sobre la plantilla gratuita
  [CoreUI](https://github.com/coreui/coreui-free-angular-admin-template). Detalle en
  [frontend/README.md](frontend/README.md).
- `docs/`: el [diseño en AWS](docs/aws.md) y las mediciones de la consulta.

Las pruebas están en `backend/src/test`.

## Probar la API con Postman
Importar `docs/postman.json`, escribir la clave en la variable `clave` de la colección y ejecutar
primero **Login**: guarda el token para las demás peticiones.

## Sobre este trabajo
En mis experiencias laborales anteriores no había tenido la oportunidad de trabajar con Java ni con AWS.
La prueba fue realizada en base a mis conocimientos en buenas prácticas de programación, usando un
código simple que puedo manejar y apoyado directamente en herramientas de IA. Cómo las usé está en
[IA.md](IA.md).
