import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./components/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'datos-perse',
    loadComponent: () =>
      import('./components/cruce-listado/cruce-listado.component').then(m => m.CruceListadoComponent)
  },
  {
    path: 'resumen-ope',
    loadComponent: () =>
      import('./components/resumen-ope-listado/resumen-ope-listado.component').then(m => m.ResumenOpeListadoComponent)
  },
  {
    path: 'resumen-siniestro',
    loadComponent: () =>
      import('./components/resumen-siniestro-listado/resumen-siniestro-listado.component').then(m => m.ResumenSiniestroListadoComponent)
  },
  {
    path: 'dinamic-siniestro',
    loadComponent: () =>
      import('./components/dinamic-siniestro-listado/dinamic-siniestro-listado.component').then(m => m.DinamicSiniestroListadoComponent)
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];
