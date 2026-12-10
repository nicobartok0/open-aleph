import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAutor, NewAutor } from '../autor.model';

export type PartialUpdateAutor = Partial<IAutor> & Pick<IAutor, 'id'>;

@Injectable()
export class AutorsService {
  readonly autorsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly autorsResource = httpResource<IAutor[]>(() => {
    const params = this.autorsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of autor that have been fetched. It is updated when the autorsResource emits a new value.
   * In case of error while fetching the autors, the signal is set to an empty array.
   */
  readonly autors = computed(() => (this.autorsResource.hasValue() ? this.autorsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/autors');
}

@Injectable({ providedIn: 'root' })
export class AutorService extends AutorsService {
  protected readonly http = inject(HttpClient);

  create(autor: NewAutor): Observable<IAutor> {
    return this.http.post<IAutor>(this.resourceUrl, autor);
  }

  update(autor: IAutor): Observable<IAutor> {
    return this.http.put<IAutor>(`${this.resourceUrl}/${encodeURIComponent(this.getAutorIdentifier(autor))}`, autor);
  }

  partialUpdate(autor: PartialUpdateAutor): Observable<IAutor> {
    return this.http.patch<IAutor>(`${this.resourceUrl}/${encodeURIComponent(this.getAutorIdentifier(autor))}`, autor);
  }

  find(id: number): Observable<IAutor> {
    return this.http.get<IAutor>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IAutor[]>> {
    const options = createRequestOption(req);
    return this.http.get<IAutor[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getAutorIdentifier(autor: Pick<IAutor, 'id'>): number {
    return autor.id;
  }

  compareAutor(o1: Pick<IAutor, 'id'> | null, o2: Pick<IAutor, 'id'> | null): boolean {
    return o1 && o2 ? this.getAutorIdentifier(o1) === this.getAutorIdentifier(o2) : o1 === o2;
  }

  addAutorToCollectionIfMissing<Type extends Pick<IAutor, 'id'>>(
    autorCollection: Type[],
    ...autorsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const autors: Type[] = autorsToCheck.filter(isPresent);
    if (autors.length > 0) {
      const autorCollectionIdentifiers = autorCollection.map(autorItem => this.getAutorIdentifier(autorItem));
      const autorsToAdd = autors.filter(autorItem => {
        const autorIdentifier = this.getAutorIdentifier(autorItem);
        if (autorCollectionIdentifiers.includes(autorIdentifier)) {
          return false;
        }
        autorCollectionIdentifiers.push(autorIdentifier);
        return true;
      });
      return [...autorsToAdd, ...autorCollection];
    }
    return autorCollection;
  }
}
