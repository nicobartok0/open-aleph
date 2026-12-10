import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IEdicion } from '../edicion.model';
import { EdicionService } from '../service/edicion.service';

const edicionResolve = (route: ActivatedRouteSnapshot): Observable<null | IEdicion> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(EdicionService);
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

export default edicionResolve;
