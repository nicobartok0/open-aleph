import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IEjemplar } from '../ejemplar.model';
import { EjemplarService } from '../service/ejemplar.service';

const ejemplarResolve = (route: ActivatedRouteSnapshot): Observable<null | IEjemplar> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(EjemplarService);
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

export default ejemplarResolve;
