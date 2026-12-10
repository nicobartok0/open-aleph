import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import FuenteResolve from './route/fuente-routing-resolve.service';

const fuenteRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/fuente').then(m => m.Fuente),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/fuente-detail').then(m => m.FuenteDetail),
    resolve: {
      fuente: FuenteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/fuente-update').then(m => m.FuenteUpdate),
    resolve: {
      fuente: FuenteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/fuente-update').then(m => m.FuenteUpdate),
    resolve: {
      fuente: FuenteResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default fuenteRoute;
