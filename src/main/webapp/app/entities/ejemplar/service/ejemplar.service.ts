import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IEjemplar, NewEjemplar } from '../ejemplar.model';

export type PartialUpdateEjemplar = Partial<IEjemplar> & Pick<IEjemplar, 'id'>;

@Injectable()
export class EjemplarsService {
  readonly ejemplarsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly ejemplarsResource = httpResource<IEjemplar[]>(() => {
    const params = this.ejemplarsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of ejemplar that have been fetched. It is updated when the ejemplarsResource emits a new value.
   * In case of error while fetching the ejemplars, the signal is set to an empty array.
   */
  readonly ejemplars = computed(() => (this.ejemplarsResource.hasValue() ? this.ejemplarsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/ejemplars');
}

@Injectable({ providedIn: 'root' })
export class EjemplarService extends EjemplarsService {
  protected readonly http = inject(HttpClient);

  create(ejemplar: NewEjemplar): Observable<IEjemplar> {
    return this.http.post<IEjemplar>(this.resourceUrl, ejemplar);
  }

  update(ejemplar: IEjemplar): Observable<IEjemplar> {
    return this.http.put<IEjemplar>(`${this.resourceUrl}/${encodeURIComponent(this.getEjemplarIdentifier(ejemplar))}`, ejemplar);
  }

  partialUpdate(ejemplar: PartialUpdateEjemplar): Observable<IEjemplar> {
    return this.http.patch<IEjemplar>(`${this.resourceUrl}/${encodeURIComponent(this.getEjemplarIdentifier(ejemplar))}`, ejemplar);
  }

  find(id: number): Observable<IEjemplar> {
    return this.http.get<IEjemplar>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IEjemplar[]>> {
    const options = createRequestOption(req);
    return this.http.get<IEjemplar[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getEjemplarIdentifier(ejemplar: Pick<IEjemplar, 'id'>): number {
    return ejemplar.id;
  }

  compareEjemplar(o1: Pick<IEjemplar, 'id'> | null, o2: Pick<IEjemplar, 'id'> | null): boolean {
    return o1 && o2 ? this.getEjemplarIdentifier(o1) === this.getEjemplarIdentifier(o2) : o1 === o2;
  }

  addEjemplarToCollectionIfMissing<Type extends Pick<IEjemplar, 'id'>>(
    ejemplarCollection: Type[],
    ...ejemplarsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const ejemplars: Type[] = ejemplarsToCheck.filter(isPresent);
    if (ejemplars.length > 0) {
      const ejemplarCollectionIdentifiers = ejemplarCollection.map(ejemplarItem => this.getEjemplarIdentifier(ejemplarItem));
      const ejemplarsToAdd = ejemplars.filter(ejemplarItem => {
        const ejemplarIdentifier = this.getEjemplarIdentifier(ejemplarItem);
        if (ejemplarCollectionIdentifiers.includes(ejemplarIdentifier)) {
          return false;
        }
        ejemplarCollectionIdentifiers.push(ejemplarIdentifier);
        return true;
      });
      return [...ejemplarsToAdd, ...ejemplarCollection];
    }
    return ejemplarCollection;
  }
}
