import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Ingresar',
    loadComponent: () => import('./features/login/login.component').then(m => m.LoginComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/layout.component').then(m => m.LayoutComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'solicitudes' },
      {
        path: 'solicitudes',
        title: 'Solicitudes de reporte',
        loadComponent: () => import('./features/solicitudes/solicitudes.component').then(m => m.SolicitudesComponent),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
