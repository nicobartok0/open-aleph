import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import EjemplarResolve from './route/ejemplar-routing-resolve.service';

const ejemplarRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/ejemplar').then(m => m.Ejemplar),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/ejemplar-detail').then(m => m.EjemplarDetail),
    resolve: {
      ejemplar: EjemplarResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/ejemplar-update').then(m => m.EjemplarUpdate),
    resolve: {
      ejemplar: EjemplarResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/ejemplar-update').then(m => m.EjemplarUpdate),
    resolve: {
      ejemplar: EjemplarResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default ejemplarRoute;
