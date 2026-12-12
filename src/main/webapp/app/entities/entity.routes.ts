import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'openAlephApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'fuente',
    data: { pageTitle: 'openAlephApp.fuente.home.title' },
    loadChildren: () => import('./fuente/fuente.routes'),
  },
  {
    path: 'obra',
    data: { pageTitle: 'openAlephApp.obra.home.title' },
    loadChildren: () => import('./obra/obra.routes'),
  },
  {
    path: 'autor',
    data: { pageTitle: 'openAlephApp.autor.home.title' },
    loadChildren: () => import('./autor/autor.routes'),
  },
  {
    path: 'edicion',
    data: { pageTitle: 'openAlephApp.edicion.home.title' },
    loadChildren: () => import('./edicion/edicion.routes'),
  },
  {
    path: 'ejemplar',
    data: { pageTitle: 'openAlephApp.ejemplar.home.title' },
    loadChildren: () => import('./ejemplar/ejemplar.routes'),
  },
  {
    path: 'prestamo',
    data: { pageTitle: 'openAlephApp.prestamo.home.title' },
    loadChildren: () => import('./prestamo/prestamo.routes'),
  },
  {
    path: 'consulta',
    data: { pageTitle: 'openAlephApp.consulta.home.title' },
    loadChildren: () => import('./consulta/consulta.routes'),
  },
  {
    path: 'resultado-de-consulta',
    data: { pageTitle: 'openAlephApp.resultadoDeConsulta.home.title' },
    loadChildren: () => import('./resultado-de-consulta/resultado-de-consulta.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'userManagement.home.title' },
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'catalogo',
    loadChildren: () => import('../catalogo/catalogo.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
