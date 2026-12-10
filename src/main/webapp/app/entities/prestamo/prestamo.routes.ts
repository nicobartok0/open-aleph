import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import PrestamoResolve from './route/prestamo-routing-resolve.service';

const prestamoRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/prestamo').then(m => m.Prestamo),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/prestamo-detail').then(m => m.PrestamoDetail),
    resolve: {
      prestamo: PrestamoResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/prestamo-update').then(m => m.PrestamoUpdate),
    resolve: {
      prestamo: PrestamoResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/prestamo-update').then(m => m.PrestamoUpdate),
    resolve: {
      prestamo: PrestamoResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default prestamoRoute;
