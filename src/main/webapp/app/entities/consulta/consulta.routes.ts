import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ConsultaResolve from './route/consulta-routing-resolve.service';

const consultaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/consulta').then(m => m.Consulta),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/consulta-detail').then(m => m.ConsultaDetail),
    resolve: {
      consulta: ConsultaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/consulta-update').then(m => m.ConsultaUpdate),
    resolve: {
      consulta: ConsultaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/consulta-update').then(m => m.ConsultaUpdate),
    resolve: {
      consulta: ConsultaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default consultaRoute;
