import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IPrestamo, NewPrestamo } from '../prestamo.model';

export type PartialUpdatePrestamo = Partial<IPrestamo> & Pick<IPrestamo, 'id'>;

type RestOf<T extends IPrestamo | NewPrestamo> = Omit<T, 'prestadoEn' | 'venceEn' | 'devueltoEn'> & {
  prestadoEn?: string | null;
  venceEn?: string | null;
  devueltoEn?: string | null;
};

export type RestPrestamo = RestOf<IPrestamo>;

export type NewRestPrestamo = RestOf<NewPrestamo>;

export type PartialUpdateRestPrestamo = RestOf<PartialUpdatePrestamo>;

@Injectable()
export class PrestamosService {
  readonly prestamosParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly prestamosResource = httpResource<RestPrestamo[]>(() => {
    const params = this.prestamosParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of prestamo that have been fetched. It is updated when the prestamosResource emits a new value.
   * In case of error while fetching the prestamos, the signal is set to an empty array.
   */
  readonly prestamos = computed(() =>
    (this.prestamosResource.hasValue() ? this.prestamosResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/prestamos');

  protected convertValueFromServer(restPrestamo: RestPrestamo): IPrestamo {
    return {
      ...restPrestamo,
      prestadoEn: restPrestamo.prestadoEn ? dayjs(restPrestamo.prestadoEn) : undefined,
      venceEn: restPrestamo.venceEn ? dayjs(restPrestamo.venceEn) : undefined,
      devueltoEn: restPrestamo.devueltoEn ? dayjs(restPrestamo.devueltoEn) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class PrestamoService extends PrestamosService {
  protected readonly http = inject(HttpClient);

  create(prestamo: NewPrestamo): Observable<IPrestamo> {
    const copy = this.convertValueFromClient(prestamo);
    return this.http.post<RestPrestamo>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(prestamo: IPrestamo): Observable<IPrestamo> {
    const copy = this.convertValueFromClient(prestamo);
    return this.http
      .put<RestPrestamo>(`${this.resourceUrl}/${encodeURIComponent(this.getPrestamoIdentifier(prestamo))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(prestamo: PartialUpdatePrestamo): Observable<IPrestamo> {
    const copy = this.convertValueFromClient(prestamo);
    return this.http
      .patch<RestPrestamo>(`${this.resourceUrl}/${encodeURIComponent(this.getPrestamoIdentifier(prestamo))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IPrestamo> {
    return this.http
      .get<RestPrestamo>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IPrestamo[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPrestamo[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getPrestamoIdentifier(prestamo: Pick<IPrestamo, 'id'>): number {
    return prestamo.id;
  }

  comparePrestamo(o1: Pick<IPrestamo, 'id'> | null, o2: Pick<IPrestamo, 'id'> | null): boolean {
    return o1 && o2 ? this.getPrestamoIdentifier(o1) === this.getPrestamoIdentifier(o2) : o1 === o2;
  }

  addPrestamoToCollectionIfMissing<Type extends Pick<IPrestamo, 'id'>>(
    prestamoCollection: Type[],
    ...prestamosToCheck: (Type | null | undefined)[]
  ): Type[] {
    const prestamos: Type[] = prestamosToCheck.filter(isPresent);
    if (prestamos.length > 0) {
      const prestamoCollectionIdentifiers = prestamoCollection.map(prestamoItem => this.getPrestamoIdentifier(prestamoItem));
      const prestamosToAdd = prestamos.filter(prestamoItem => {
        const prestamoIdentifier = this.getPrestamoIdentifier(prestamoItem);
        if (prestamoCollectionIdentifiers.includes(prestamoIdentifier)) {
          return false;
        }
        prestamoCollectionIdentifiers.push(prestamoIdentifier);
        return true;
      });
      return [...prestamosToAdd, ...prestamoCollection];
    }
    return prestamoCollection;
  }

  protected convertValueFromClient<T extends IPrestamo | NewPrestamo | PartialUpdatePrestamo>(prestamo: T): RestOf<T> {
    return {
      ...prestamo,
      prestadoEn: prestamo.prestadoEn?.toJSON() ?? null,
      venceEn: prestamo.venceEn?.toJSON() ?? null,
      devueltoEn: prestamo.devueltoEn?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestPrestamo): IPrestamo {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestPrestamo[]): IPrestamo[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
