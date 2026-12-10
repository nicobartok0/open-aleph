import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AutorResolve from './route/autor-routing-resolve.service';

const autorRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/autor').then(m => m.Autor),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/autor-detail').then(m => m.AutorDetail),
    resolve: {
      autor: AutorResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/autor-update').then(m => m.AutorUpdate),
    resolve: {
      autor: AutorResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/autor-update').then(m => m.AutorUpdate),
    resolve: {
      autor: AutorResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default autorRoute;
