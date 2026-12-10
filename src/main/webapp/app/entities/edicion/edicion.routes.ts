import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EdicionResolve from './route/edicion-routing-resolve.service';

const edicionRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/edicion').then(m => m.Edicion),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/edicion-detail').then(m => m.EdicionDetail),
    resolve: {
      edicion: EdicionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/edicion-update').then(m => m.EdicionUpdate),
    resolve: {
      edicion: EdicionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/edicion-update').then(m => m.EdicionUpdate),
    resolve: {
      edicion: EdicionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default edicionRoute;
