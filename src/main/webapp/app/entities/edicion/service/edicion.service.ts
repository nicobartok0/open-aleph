import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IEdicion, NewEdicion } from '../edicion.model';

export type PartialUpdateEdicion = Partial<IEdicion> & Pick<IEdicion, 'id'>;

@Injectable()
export class EdicionsService {
  readonly edicionsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly edicionsResource = httpResource<IEdicion[]>(() => {
    const params = this.edicionsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of edicion that have been fetched. It is updated when the edicionsResource emits a new value.
   * In case of error while fetching the edicions, the signal is set to an empty array.
   */
  readonly edicions = computed(() => (this.edicionsResource.hasValue() ? this.edicionsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/edicions');
}

@Injectable({ providedIn: 'root' })
export class EdicionService extends EdicionsService {
  protected readonly http = inject(HttpClient);

  create(edicion: NewEdicion): Observable<IEdicion> {
    return this.http.post<IEdicion>(this.resourceUrl, edicion);
  }

  update(edicion: IEdicion): Observable<IEdicion> {
    return this.http.put<IEdicion>(`${this.resourceUrl}/${encodeURIComponent(this.getEdicionIdentifier(edicion))}`, edicion);
  }

  partialUpdate(edicion: PartialUpdateEdicion): Observable<IEdicion> {
    return this.http.patch<IEdicion>(`${this.resourceUrl}/${encodeURIComponent(this.getEdicionIdentifier(edicion))}`, edicion);
  }

  find(id: number): Observable<IEdicion> {
    return this.http.get<IEdicion>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IEdicion[]>> {
    const options = createRequestOption(req);
    return this.http.get<IEdicion[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getEdicionIdentifier(edicion: Pick<IEdicion, 'id'>): number {
    return edicion.id;
  }

  compareEdicion(o1: Pick<IEdicion, 'id'> | null, o2: Pick<IEdicion, 'id'> | null): boolean {
    return o1 && o2 ? this.getEdicionIdentifier(o1) === this.getEdicionIdentifier(o2) : o1 === o2;
  }

  addEdicionToCollectionIfMissing<Type extends Pick<IEdicion, 'id'>>(
    edicionCollection: Type[],
    ...edicionsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const edicions: Type[] = edicionsToCheck.filter(isPresent);
    if (edicions.length > 0) {
      const edicionCollectionIdentifiers = edicionCollection.map(edicionItem => this.getEdicionIdentifier(edicionItem));
      const edicionsToAdd = edicions.filter(edicionItem => {
        const edicionIdentifier = this.getEdicionIdentifier(edicionItem);
        if (edicionCollectionIdentifiers.includes(edicionIdentifier)) {
          return false;
        }
        edicionCollectionIdentifiers.push(edicionIdentifier);
        return true;
      });
      return [...edicionsToAdd, ...edicionCollection];
    }
    return edicionCollection;
  }
}
