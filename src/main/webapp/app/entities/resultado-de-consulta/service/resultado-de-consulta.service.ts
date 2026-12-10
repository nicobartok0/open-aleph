import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IResultadoDeConsulta, NewResultadoDeConsulta } from '../resultado-de-consulta.model';

export type PartialUpdateResultadoDeConsulta = Partial<IResultadoDeConsulta> & Pick<IResultadoDeConsulta, 'id'>;

@Injectable()
export class ResultadoDeConsultasService {
  readonly resultadoDeConsultasParams = signal<
    Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined
  >(undefined);
  readonly resultadoDeConsultasResource = httpResource<IResultadoDeConsulta[]>(() => {
    const params = this.resultadoDeConsultasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of resultadoDeConsulta that have been fetched. It is updated when the resultadoDeConsultasResource emits a new value.
   * In case of error while fetching the resultadoDeConsultas, the signal is set to an empty array.
   */
  readonly resultadoDeConsultas = computed(() =>
    this.resultadoDeConsultasResource.hasValue() ? this.resultadoDeConsultasResource.value() : [],
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/resultado-de-consultas');
}

@Injectable({ providedIn: 'root' })
export class ResultadoDeConsultaService extends ResultadoDeConsultasService {
  protected readonly http = inject(HttpClient);

  create(resultadoDeConsulta: NewResultadoDeConsulta): Observable<IResultadoDeConsulta> {
    return this.http.post<IResultadoDeConsulta>(this.resourceUrl, resultadoDeConsulta);
  }

  update(resultadoDeConsulta: IResultadoDeConsulta): Observable<IResultadoDeConsulta> {
    return this.http.put<IResultadoDeConsulta>(
      `${this.resourceUrl}/${encodeURIComponent(this.getResultadoDeConsultaIdentifier(resultadoDeConsulta))}`,
      resultadoDeConsulta,
    );
  }

  partialUpdate(resultadoDeConsulta: PartialUpdateResultadoDeConsulta): Observable<IResultadoDeConsulta> {
    return this.http.patch<IResultadoDeConsulta>(
      `${this.resourceUrl}/${encodeURIComponent(this.getResultadoDeConsultaIdentifier(resultadoDeConsulta))}`,
      resultadoDeConsulta,
    );
  }

  find(id: number): Observable<IResultadoDeConsulta> {
    return this.http.get<IResultadoDeConsulta>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IResultadoDeConsulta[]>> {
    const options = createRequestOption(req);
    return this.http.get<IResultadoDeConsulta[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getResultadoDeConsultaIdentifier(resultadoDeConsulta: Pick<IResultadoDeConsulta, 'id'>): number {
    return resultadoDeConsulta.id;
  }

  compareResultadoDeConsulta(o1: Pick<IResultadoDeConsulta, 'id'> | null, o2: Pick<IResultadoDeConsulta, 'id'> | null): boolean {
    return o1 && o2 ? this.getResultadoDeConsultaIdentifier(o1) === this.getResultadoDeConsultaIdentifier(o2) : o1 === o2;
  }

  addResultadoDeConsultaToCollectionIfMissing<Type extends Pick<IResultadoDeConsulta, 'id'>>(
    resultadoDeConsultaCollection: Type[],
    ...resultadoDeConsultasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const resultadoDeConsultas: Type[] = resultadoDeConsultasToCheck.filter(isPresent);
    if (resultadoDeConsultas.length > 0) {
      const resultadoDeConsultaCollectionIdentifiers = resultadoDeConsultaCollection.map(resultadoDeConsultaItem =>
        this.getResultadoDeConsultaIdentifier(resultadoDeConsultaItem),
      );
      const resultadoDeConsultasToAdd = resultadoDeConsultas.filter(resultadoDeConsultaItem => {
        const resultadoDeConsultaIdentifier = this.getResultadoDeConsultaIdentifier(resultadoDeConsultaItem);
        if (resultadoDeConsultaCollectionIdentifiers.includes(resultadoDeConsultaIdentifier)) {
          return false;
        }
        resultadoDeConsultaCollectionIdentifiers.push(resultadoDeConsultaIdentifier);
        return true;
      });
      return [...resultadoDeConsultasToAdd, ...resultadoDeConsultaCollection];
    }
    return resultadoDeConsultaCollection;
  }
}
