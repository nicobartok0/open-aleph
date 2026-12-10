import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IObra, NewObra } from '../obra.model';

export type PartialUpdateObra = Partial<IObra> & Pick<IObra, 'id'>;

@Injectable()
export class ObrasService {
  readonly obrasParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly obrasResource = httpResource<IObra[]>(() => {
    const params = this.obrasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of obra that have been fetched. It is updated when the obrasResource emits a new value.
   * In case of error while fetching the obras, the signal is set to an empty array.
   */
  readonly obras = computed(() => (this.obrasResource.hasValue() ? this.obrasResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/obras');
}

@Injectable({ providedIn: 'root' })
export class ObraService extends ObrasService {
  protected readonly http = inject(HttpClient);

  create(obra: NewObra): Observable<IObra> {
    return this.http.post<IObra>(this.resourceUrl, obra);
  }

  update(obra: IObra): Observable<IObra> {
    return this.http.put<IObra>(`${this.resourceUrl}/${encodeURIComponent(this.getObraIdentifier(obra))}`, obra);
  }

  partialUpdate(obra: PartialUpdateObra): Observable<IObra> {
    return this.http.patch<IObra>(`${this.resourceUrl}/${encodeURIComponent(this.getObraIdentifier(obra))}`, obra);
  }

  find(id: number): Observable<IObra> {
    return this.http.get<IObra>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IObra[]>> {
    const options = createRequestOption(req);
    return this.http.get<IObra[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getObraIdentifier(obra: Pick<IObra, 'id'>): number {
    return obra.id;
  }

  compareObra(o1: Pick<IObra, 'id'> | null, o2: Pick<IObra, 'id'> | null): boolean {
    return o1 && o2 ? this.getObraIdentifier(o1) === this.getObraIdentifier(o2) : o1 === o2;
  }

  addObraToCollectionIfMissing<Type extends Pick<IObra, 'id'>>(
    obraCollection: Type[],
    ...obrasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const obras: Type[] = obrasToCheck.filter(isPresent);
    if (obras.length > 0) {
      const obraCollectionIdentifiers = obraCollection.map(obraItem => this.getObraIdentifier(obraItem));
      const obrasToAdd = obras.filter(obraItem => {
        const obraIdentifier = this.getObraIdentifier(obraItem);
        if (obraCollectionIdentifiers.includes(obraIdentifier)) {
          return false;
        }
        obraCollectionIdentifiers.push(obraIdentifier);
        return true;
      });
      return [...obrasToAdd, ...obraCollection];
    }
    return obraCollection;
  }
}
