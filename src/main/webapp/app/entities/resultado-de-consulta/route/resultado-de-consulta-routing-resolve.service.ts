import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IResultadoDeConsulta } from '../resultado-de-consulta.model';
import { ResultadoDeConsultaService } from '../service/resultado-de-consulta.service';

const resultadoDeConsultaResolve = (route: ActivatedRouteSnapshot): Observable<null | IResultadoDeConsulta> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(ResultadoDeConsultaService);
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

export default resultadoDeConsultaResolve;
