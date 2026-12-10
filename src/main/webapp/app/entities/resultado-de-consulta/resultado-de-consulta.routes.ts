import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ResultadoDeConsultaResolve from './route/resultado-de-consulta-routing-resolve.service';

const resultadoDeConsultaRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/resultado-de-consulta').then(m => m.ResultadoDeConsulta),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/resultado-de-consulta-detail').then(m => m.ResultadoDeConsultaDetail),
    resolve: {
      resultadoDeConsulta: ResultadoDeConsultaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/resultado-de-consulta-update').then(m => m.ResultadoDeConsultaUpdate),
    resolve: {
      resultadoDeConsulta: ResultadoDeConsultaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/resultado-de-consulta-update').then(m => m.ResultadoDeConsultaUpdate),
    resolve: {
      resultadoDeConsulta: ResultadoDeConsultaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default resultadoDeConsultaRoute;
