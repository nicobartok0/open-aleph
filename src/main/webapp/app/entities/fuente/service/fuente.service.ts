import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IFuente, NewFuente } from '../fuente.model';

export type PartialUpdateFuente = Partial<IFuente> & Pick<IFuente, 'id'>;

@Injectable()
export class FuentesService {
  readonly fuentesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly fuentesResource = httpResource<IFuente[]>(() => {
    const params = this.fuentesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of fuente that have been fetched. It is updated when the fuentesResource emits a new value.
   * In case of error while fetching the fuentes, the signal is set to an empty array.
   */
  readonly fuentes = computed(() => (this.fuentesResource.hasValue() ? this.fuentesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/fuentes');
}

@Injectable({ providedIn: 'root' })
export class FuenteService extends FuentesService {
  protected readonly http = inject(HttpClient);

  create(fuente: NewFuente): Observable<IFuente> {
    return this.http.post<IFuente>(this.resourceUrl, fuente);
  }

  update(fuente: IFuente): Observable<IFuente> {
    return this.http.put<IFuente>(`${this.resourceUrl}/${encodeURIComponent(this.getFuenteIdentifier(fuente))}`, fuente);
  }

  partialUpdate(fuente: PartialUpdateFuente): Observable<IFuente> {
    return this.http.patch<IFuente>(`${this.resourceUrl}/${encodeURIComponent(this.getFuenteIdentifier(fuente))}`, fuente);
  }

  find(id: number): Observable<IFuente> {
    return this.http.get<IFuente>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IFuente[]>> {
    const options = createRequestOption(req);
    return this.http.get<IFuente[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getFuenteIdentifier(fuente: Pick<IFuente, 'id'>): number {
    return fuente.id;
  }

  compareFuente(o1: Pick<IFuente, 'id'> | null, o2: Pick<IFuente, 'id'> | null): boolean {
    return o1 && o2 ? this.getFuenteIdentifier(o1) === this.getFuenteIdentifier(o2) : o1 === o2;
  }

  addFuenteToCollectionIfMissing<Type extends Pick<IFuente, 'id'>>(
    fuenteCollection: Type[],
    ...fuentesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const fuentes: Type[] = fuentesToCheck.filter(isPresent);
    if (fuentes.length > 0) {
      const fuenteCollectionIdentifiers = fuenteCollection.map(fuenteItem => this.getFuenteIdentifier(fuenteItem));
      const fuentesToAdd = fuentes.filter(fuenteItem => {
        const fuenteIdentifier = this.getFuenteIdentifier(fuenteItem);
        if (fuenteCollectionIdentifiers.includes(fuenteIdentifier)) {
          return false;
        }
        fuenteCollectionIdentifiers.push(fuenteIdentifier);
        return true;
      });
      return [...fuentesToAdd, ...fuenteCollection];
    }
    return fuenteCollection;
  }
}
