import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

const catalogoRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./busqueda/busqueda.component').then(m => m.Busqueda),
    canActivate: [UserRouteAccessService],
  },
];

export default catalogoRoute;
