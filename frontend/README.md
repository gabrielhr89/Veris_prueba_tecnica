# Frontend · Solicitudes de reporte

Angular 20. El diseño parte de la plantilla gratuita
[CoreUI Free Angular](https://github.com/coreui/coreui-free-angular-admin-template) (licencia MIT).
Se conservó su diseño (menú lateral, encabezado, pie y login), se quitaron las pantallas de ejemplo y se usaron los colores
azul `#161d49` y naranja `#f86a1e`.

## Levantar

```
npm install
npm start
```

Abre http://localhost:4200

## Componentes globales

Los añadí para facilitar el desarrollo: se escriben una vez y se usan en todas las pantallas.
Están en `src/app/shared`.

### `app-campo`: entradas con validación

Muestra la etiqueta, el control y el error debajo. Sirve para texto, fecha, clave,
lista desplegable y área de texto.

```html
<app-campo etiqueta="Fecha desde" tipo="date" [control]="formulario.controls.fechaDesde" />
```

Con `tipo="numero"` solo admite dígitos; con `filtro="usuario"` solo letras, números,
punto, guion y guion bajo. El filtro se aplica al escribir y al pegar.

```html
<app-campo etiqueta="Cantidad" tipo="numero" [maximo]="6" [control]="cantidad" />
```

### `validaciones.ts`

Reglas reutilizables: campo obligatorio, correos válidos, fechas entre 2000 y 2100, rango
máximo de 3 meses y el mensaje que corresponde a cada error. Las longitudes máximas están
en `MAXIMO`, acordes con las columnas de la base.

El backend debe repetir estas validaciones, porque las del navegador se pueden saltar.

### `app-boton`: botón global

Tiene cuatro estilos (`primario`, `acento`, `borde`, `peligro`). Mientras carga muestra un
texto y se deshabilita, así no se envía dos veces.

```html
<app-boton tipo="submit" [cargando]="guardando()" textoCargando="Guardando…">Guardar</app-boton>
```

### `app-modal`: ventana modal

Recibe el título y el contenido. Se muestra u oculta con `@if`.

```html
@if (abierto()) {
  <app-modal titulo="Nueva solicitud" (cerrar)="abierto.set(false)">
    ...
  </app-modal>
}
```

### `app-tabla`: tabla reutilizable

Recibe las columnas y las filas. Incluye paginación en servidor, selector de registros por
página y los estados de carga, sin resultados y error. Las acciones de cada fila se pasan
con un `ng-template`.

```html
<app-tabla [columnas]="columnas" [filas]="filas()" [total]="total()" (cambioPagina)="irAPagina($event)">
  <ng-template let-fila> ... </ng-template>
</app-tabla>
```

### `app-spinner`: indicador de carga

Recibe el texto que se ve en pantalla. Con `[pantalla]="true"` cubre la ventana mientras
se ingresa, guarda, anula o envía a generar.

```html
<app-spinner texto="Guardando…" />
```

### `app-mensajes` y `MensajesService`: confirmaciones y avisos

Un solo componente para toda la aplicación. Desde cualquier pantalla se pide una
confirmación, con motivo si hace falta, o se muestra un aviso.

```ts
const { aceptado, motivo } = await this.mensajes.confirmar({
  titulo: 'Anular solicitud',
  mensaje: 'No se podrá reactivar.',
  textoAceptar: 'Anular',
  pideMotivo: true,
});

this.mensajes.exito('Solicitud anulada.');
```

## Capa de modelos

En `core/models`. Todo lo que llega del servidor pasa por aquí antes de llegar a la pantalla,
para que la aplicación no se caiga si un objeto cambia:

- Reconoce el mismo nombre escrito distinto (`fecha_desde`, `fechaDesde`, `FechaDesde`).
- Admite nombres alternativos declarados en el modelo.
- Si falta un campo usa un valor seguro.
- Los estados y sus nombres no están escritos en el front: vienen de la tabla `estado_solicitud`.

Si un campo cambia a un nombre totalmente distinto, sale vacío y se corrige en el modelo.

## Llamadas a la API

En `core/api`. Las pantallas no llaman al servidor directamente: usan `SolicitudService`.
La dirección de la API se configura en `core/config.ts`.

## Seguridad

### Guard

Es una función que Angular ejecuta **antes de abrir una ruta** y decide si deja pasar.
Está en `core/auth/auth.guard.ts`:

1. Revisa si hay una sesión vigente.
2. Si la hay, abre la pantalla.
3. Si no, redirige a `/login`.

Se activa en `app.routes.ts` con `canActivate: [authGuard]`. Solo protege la navegación:
quien protege los datos es el backend, validando el token.

### Interceptor

Actúa en cada petición HTTP: agrega el token a las peticiones de nuestra API y, si recibe
un 401, cierra la sesión.

### Sesión expirada

Al vencer el token o recibir un 401 se vuelve al login con un aviso.

### Datos del servidor

No se usa `innerHTML`: los datos se muestran con interpolación.

### Dónde se guarda el token

En `sessionStorage`: se mantiene al recargar la página y se borra al cerrar la pestaña.

**Riesgo asumido:** si alguien logra ejecutar un script en la página (XSS), puede leerlo.
Se reduce evitando `innerHTML`, con tokens de corta duración y con dependencias actualizadas.
La alternativa es una cookie `HttpOnly`, que un script no puede leer.
