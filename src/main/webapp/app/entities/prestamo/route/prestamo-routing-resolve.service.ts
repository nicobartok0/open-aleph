import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IPrestamo } from '../prestamo.model';
import { PrestamoService } from '../service/prestamo.service';

const prestamoResolve = (route: ActivatedRouteSnapshot): Observable<null | IPrestamo> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(PrestamoService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default prestamoResolve;
