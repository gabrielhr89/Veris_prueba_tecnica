# Cómo quedaría en AWS

## Diagrama

```mermaid
flowchart LR
  U[Usuario] --> A[Backend]
  A --> Q[Cola SQS]
  E[EventBridge<br/>fin de mes] --> M[Tarea mensual]
  M --> B[(Base RDS)]
  M --> Q
  Q --> T[Trabajador]
  A --> B
  T --> B
  T --> S[Archivos S3]
  T --> C[Correo SES]
  Q --> X[Cola de errores]
```

## El recorrido

1. El usuario pulsa **Generar** y el backend deja la solicitud en la cola.
2. El trabajador la toma, arma el reporte y guarda el archivo.
3. Envía un correo avisando que está listo.
4. El usuario entra a la aplicación y lo descarga.

El último día del mes, una tarea crea las solicitudes y las deja en la misma cola.

## Qué usé y por qué

| Servicio | Para qué | Por qué |
|---|---|---|
| SQS | Cola de solicitudes | No se pierden y el usuario no espera |
| ECS Fargate | Correr el backend y el trabajador | No hay que administrar servidores y el reporte puede tardar |
| RDS | Base PostgreSQL | La misma base que en local |
| S3 | Guardar archivos | Es privado y barato |
| SES | Enviar correos | Es el servicio de correo de AWS |
| EventBridge | Tarea de fin de mes | Se ejecuta sola en la fecha indicada |

El trabajador hace máximo **5 reportes a la vez** para no saturar la base. Si cada uno tarda 10
minutos, son unos 30 por hora: con 200 solicitudes, las últimas esperarían varias horas.

## Si algo falla

- La solicitud queda en **Error** y se ve el motivo en el historial.
- La cola la vuelve a intentar. Después de 3 fallos pasa a la cola de errores.
- Soporte corrige el problema y pulsa **Generar** otra vez, sin tocar la base.
- Si está anulada, no se genera nada.
- Para no repetir correos se guarda la fecha de envío. Queda un caso raro: que el sistema se caiga
  justo después de enviar y antes de guardar esa fecha.

## Seguridad y control

- **Permisos (IAM):** cada parte solo puede lo que necesita. El backend escribe en la cola y lee
  archivos; el trabajador lee la cola, guarda archivos y envía correos.
- **Claves:** en Secrets Manager, nunca en el código.
- **Registros:** en CloudWatch, sin datos de pacientes.
- **Alarmas:** si hay mensajes en la cola de errores o si la base está muy cargada.
- **Archivos:** no son públicos y se borran a los 7 días.

## Costo aproximado al mes

Es una estimación; habría que confirmarla en la calculadora de AWS.

| Qué | USD |
|---|---|
| Backend y trabajador (ECS) | 35 |
| Base de datos (RDS) | 15 |
| Balanceador de entrada | 20 |
| Cola, archivos, correo y registros | 10 |
| **Total** | **unos 80** |

## Qué probé

No usé una cuenta de AWS. Lo probé en mi computadora con imitaciones: ElasticMQ (en lugar de SQS),
S3Mock (S3) y Mailpit (SES). El trabajador y la tarea mensual corren dentro del mismo backend.

- **Camino normal:** la solicitud quedó Generada y llegó el correo.
- **Con error:** apagué el correo y quedó en Error; al encenderlo, se reintentó y quedó Generada.
