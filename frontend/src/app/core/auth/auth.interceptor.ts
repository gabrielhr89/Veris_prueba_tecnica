import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { CONFIG } from '../config';
import { AuthService } from './auth.service';

/** Añade el token solo a nuestra API y cierra la sesión ante un 401. */
export const authInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const auth = inject(AuthService);
  const esNuestraApi = peticion.url.startsWith(`${CONFIG.apiUrl}/`);
  const esLogin = peticion.url.endsWith('/v1/auth/login');
  const token = auth.token();

  const conToken = esNuestraApi && !esLogin && token
    ? peticion.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : peticion;

  return siguiente(conToken).pipe(
    catchError((error: unknown) => {
      if (esNuestraApi && !esLogin && error instanceof HttpErrorResponse && error.status === 401) {
        auth.salir(true);
      }
      return throwError(() => error);
    }),
  );
};
