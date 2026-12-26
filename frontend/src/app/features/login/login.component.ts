import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { mensajeDeError } from '../../core/api/error-api';
import { AuthService } from '../../core/auth/auth.service';
import { BotonComponent } from '../../shared/boton.component';
import { CampoComponent } from '../../shared/campo.component';
import { MensajesService } from '../../shared/mensajes.service';
import { SpinnerComponent } from '../../shared/spinner.component';
import { MAXIMO } from '../../shared/validaciones';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, CampoComponent, BotonComponent, SpinnerComponent],
  template: `
    @if (enviando()) {
      <app-spinner texto="Ingresando…" [pantalla]="true" />
    }
    <div class="bg-body-tertiary min-vh-100 d-flex align-items-center p-3">
      <div class="container-md">
        <div class="row justify-content-center">
          <div class="col-lg-10 col-xl-8">
            <div class="card-group shadow-sm">
              <div class="card p-4">
                <form class="card-body d-grid gap-3" [formGroup]="formulario" (ngSubmit)="ingresar()">
                  <div>
                    <h1>Ingresar</h1>
                    <p class="text-body-secondary mb-0">Ingrese a su cuenta</p>
                  </div>
                  @if (expirada) {
                    <div class="alert alert-warning py-2 mb-0 small">Su sesión expiró. Ingrese de nuevo.</div>
                  }
                  @if (error()) {
                    <div class="alert alert-danger py-2 mb-0 small">{{ error() }}</div>
                  }
                  <app-campo etiqueta="Usuario" icono="cilUser" [control]="formulario.controls.usuario"
                             autocompletar="username" filtro="usuario" [maximo]="maximo.usuario" />
                  <app-campo etiqueta="Clave" tipo="password" icono="cilLockLocked"
                             [control]="formulario.controls.clave" autocompletar="current-password"
                             [maximo]="maximo.clave" />
                  <div>
                    <app-boton tipo="submit" [cargando]="enviando()" textoCargando="Ingresando…">
                      Ingresar
                    </app-boton>
                  </div>
                </form>
              </div>
              <div class="card text-white bg-primary py-5 panel">
                <div class="card-body text-center d-flex flex-column justify-content-center">
                  <h2>Salud · Reportes</h2>
                  <p class="mb-0">Solicitudes de reportes de órdenes pendientes por facturar.</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: `.panel { min-width: 44%; }`,
})
export class LoginComponent {
  readonly maximo = MAXIMO;
  private auth = inject(AuthService);
  private mensajes = inject(MensajesService);
  private router = inject(Router);
  readonly expirada = inject(ActivatedRoute).snapshot.queryParamMap.has('expirada');
  readonly enviando = signal(false);
  readonly error = signal('');
  readonly formulario = new FormGroup({
    usuario: new FormControl('', { nonNullable: true, validators: Validators.required }),
    clave: new FormControl('', { nonNullable: true, validators: Validators.required }),
  });

  ingresar(): void {
    this.formulario.markAllAsTouched();
    if (this.formulario.invalid || this.enviando()) return;
    this.enviando.set(true);
    this.error.set('');
    const { usuario, clave } = this.formulario.getRawValue();
    this.auth.ingresar(usuario, clave)
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: () => {
          this.mensajes.exito(`Sesión iniciada. Bienvenido, ${usuario}.`);
          this.router.navigate(['/solicitudes']);
        },
        error: e => this.error.set(mensajeDeError(e)),
      });
  }
}
