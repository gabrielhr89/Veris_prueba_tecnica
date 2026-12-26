import { INavData } from '@coreui/angular';

/** Opciones del menú lateral. Una pantalla nueva se agrega aquí y en app.routes.ts. */
export const navItems: INavData[] = [
  { title: true, name: 'Reportes' },
  { name: 'Solicitudes', url: '/solicitudes', iconComponent: { name: 'cil-description' } },
];
