import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IConsulta, NewConsulta } from '../consulta.model';

export type PartialUpdateConsulta = Partial<IConsulta> & Pick<IConsulta, 'id'>;

type RestOf<T extends IConsulta | NewConsulta> = Omit<T, 'ejecutadaEn'> & {
  ejecutadaEn?: string | null;
};

export type RestConsulta = RestOf<IConsulta>;

export type NewRestConsulta = RestOf<NewConsulta>;

export type PartialUpdateRestConsulta = RestOf<PartialUpdateConsulta>;

@Injectable()
export class ConsultasService {
  readonly consultasParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly consultasResource = httpResource<RestConsulta[]>(() => {
    const params = this.consultasParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of consulta that have been fetched. It is updated when the consultasResource emits a new value.
   * In case of error while fetching the consultas, the signal is set to an empty array.
   */
  readonly consultas = computed(() =>
    (this.consultasResource.hasValue() ? this.consultasResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/consultas');

  protected convertValueFromServer(restConsulta: RestConsulta): IConsulta {
    return {
      ...restConsulta,
      ejecutadaEn: restConsulta.ejecutadaEn ? dayjs(restConsulta.ejecutadaEn) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class ConsultaService extends ConsultasService {
  protected readonly http = inject(HttpClient);

  create(consulta: NewConsulta): Observable<IConsulta> {
    const copy = this.convertValueFromClient(consulta);
    return this.http.post<RestConsulta>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(consulta: IConsulta): Observable<IConsulta> {
    const copy = this.convertValueFromClient(consulta);
    return this.http
      .put<RestConsulta>(`${this.resourceUrl}/${encodeURIComponent(this.getConsultaIdentifier(consulta))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(consulta: PartialUpdateConsulta): Observable<IConsulta> {
    const copy = this.convertValueFromClient(consulta);
    return this.http
      .patch<RestConsulta>(`${this.resourceUrl}/${encodeURIComponent(this.getConsultaIdentifier(consulta))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IConsulta> {
    return this.http
      .get<RestConsulta>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IConsulta[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestConsulta[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getConsultaIdentifier(consulta: Pick<IConsulta, 'id'>): number {
    return consulta.id;
  }

  compareConsulta(o1: Pick<IConsulta, 'id'> | null, o2: Pick<IConsulta, 'id'> | null): boolean {
    return o1 && o2 ? this.getConsultaIdentifier(o1) === this.getConsultaIdentifier(o2) : o1 === o2;
  }

  addConsultaToCollectionIfMissing<Type extends Pick<IConsulta, 'id'>>(
    consultaCollection: Type[],
    ...consultasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const consultas: Type[] = consultasToCheck.filter(isPresent);
    if (consultas.length > 0) {
      const consultaCollectionIdentifiers = consultaCollection.map(consultaItem => this.getConsultaIdentifier(consultaItem));
      const consultasToAdd = consultas.filter(consultaItem => {
        const consultaIdentifier = this.getConsultaIdentifier(consultaItem);
        if (consultaCollectionIdentifiers.includes(consultaIdentifier)) {
          return false;
        }
        consultaCollectionIdentifiers.push(consultaIdentifier);
        return true;
      });
      return [...consultasToAdd, ...consultaCollection];
    }
    return consultaCollection;
  }

  protected convertValueFromClient<T extends IConsulta | NewConsulta | PartialUpdateConsulta>(consulta: T): RestOf<T> {
    return {
      ...consulta,
      ejecutadaEn: consulta.ejecutadaEn?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestConsulta): IConsulta {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestConsulta[]): IConsulta[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
