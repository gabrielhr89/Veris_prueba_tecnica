import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { map, tap } from 'rxjs';
import { CONFIG } from '../config';
import { leer, numero, texto } from '../models/lectura';

interface Sesion {
  token: string;
  usuario: string;
  expira: number;
}

const CLAVE = 'sesion';

/**
 * El token se guarda en sessionStorage: sobrevive a recargar la página y se borra al
 * cerrar la pestaña. Riesgo asumido: un script inyectado (XSS) podría leerlo.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private temporizador?: ReturnType<typeof setTimeout>;
  readonly sesion = signal<Sesion | null>(this.restaurar());

  constructor() {
    this.programarExpiracion();
  }

  token(): string | null {
    const sesion = this.sesion();
    return sesion && sesion.expira > Date.now() ? sesion.token : null;
  }

  ingresar(usuario: string, clave: string) {
    return this.http.post<unknown>(`${CONFIG.apiUrl}/v1/auth/login`, { usuario, clave }).pipe(
      map(r => {
        const token = texto(leer(r, 'token', 'accessToken'));
        if (!token) throw new Error('Respuesta de login sin token');
        const segundos = numero(leer(r, 'expiraEnSegundos', 'expiresIn'), 900);
        return { token, usuario, expira: Date.now() + segundos * 1000 };
      }),
      tap(sesion => {
        sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
        this.sesion.set(sesion);
        this.programarExpiracion();
      }),
    );
  }

  salir(expirada = false): void {
    clearTimeout(this.temporizador);
    sessionStorage.removeItem(CLAVE);
    this.sesion.set(null);
    this.router.navigate(['/login'], { queryParams: expirada ? { expirada: 1 } : {} });
  }

  private programarExpiracion(): void {
    clearTimeout(this.temporizador);
    const sesion = this.sesion();
    if (sesion) {
      this.temporizador = setTimeout(() => this.salir(true), sesion.expira - Date.now());
    }
  }

  private restaurar(): Sesion | null {
    try {
      const sesion = JSON.parse(sessionStorage.getItem(CLAVE) ?? 'null') as Sesion | null;
      return sesion && sesion.expira > Date.now() ? sesion : null;
    } catch {
      return null;
    }
  }
}
