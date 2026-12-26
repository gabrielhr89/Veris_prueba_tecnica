## Herramientas y para qué

Usé **Claude Code** (Claude, de Anthropic).

Me apoyé en ella **sobre todo en Java, AWS y la generación de datos aleatorios**: conocía Java y poco
AWS, y la usé para aprender y para generar buena parte de ese código y del diseño, avanzando paso
a paso.

## Tres prompts relevantes

**1. Datos aleatorios**
> "¿Cómo se relaciona cada orden con el id del convenio? Estás poniendo convenios al azar."

Contexto y reglas: PostgreSQL, al menos 200.000 órdenes con `generate_series`

**2. AWS**
> "Quiero que me expliques AWS."

**3. Backend**
> "Ayúdame a armar el backend paso a paso, para aprender la sintaxis de JAVA explicándome cada parte."

Contexto y reglas: Java 21 y Spring Boot 3, capas API, BO y DAO que pide el PDF.

## Respuestas de la IA que corregí

**1. Tablas sin constraints**
En la consulta sobre Datos aleatorios, la IA me propuso tablas
sin los constraints necesarios. Los agregué dentro de cada create
table (claves foráneas, unique y check), para que la base no acepte
datos inválidos aunque falle la aplicación.

**2. Estados sin tablas catálogo**
Cuando pedí que me genere el insert de los datos aleatorios, la IA
puso los estados (PEN, FAC, ANU) escritos directamente, sin ninguna
tabla catálogo. Lo cambié creando los catálogos con clave foránea en
las tablas, para que un estado que no exista se rechace y los valores
válidos queden en un solo lugar con su nombre.

## Cómo verifiqué

- **Consulta resumen:** `EXPLAIN ANALYZE` antes y después del índice: de 16,8 ms y 3402 páginas a
  5,0 ms y 54 páginas (`docs/`).
- **Procedimiento:** generó 11 líneas para mi solicitud de prueba.
- **Dos procesos:** dos llamadas a `tomar_solicitud` sobre la misma solicitud: una devolvió `true`
  y la otra `false`.
- **Pruebas unitarias:** 7 pruebas de las reglas de editar, anular, generar y acceso por empresa.
- **Camino principal:** la solicitud pasó por la cola, quedó Generada y llegó el correo a Mailpit.
- **Caso de error:** con el correo apagado quedó en Error con su motivo; al encenderlo, el reintento
  la dejó en Generada.
