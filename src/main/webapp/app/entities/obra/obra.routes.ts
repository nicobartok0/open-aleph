import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ObraResolve from './route/obra-routing-resolve.service';

const obraRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/obra').then(m => m.Obra),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/obra-detail').then(m => m.ObraDetail),
    resolve: {
      obra: ObraResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/obra-update').then(m => m.ObraUpdate),
    resolve: {
      obra: ObraResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/obra-update').then(m => m.ObraUpdate),
    resolve: {
      obra: ObraResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default obraRoute;
