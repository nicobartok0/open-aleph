import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IResultadoDeConsulta } from '../resultado-de-consulta.model';
import {
  sampleWithFullData,
  sampleWithNewData,
  sampleWithPartialData,
  sampleWithRequiredData,
} from '../resultado-de-consulta.test-samples';

import { ResultadoDeConsultaService } from './resultado-de-consulta.service';

const requireRestSample: IResultadoDeConsulta = {
  ...sampleWithRequiredData,
};

describe('ResultadoDeConsulta Service', () => {
  let service: ResultadoDeConsultaService;
  let httpMock: HttpTestingController;
  let expectedResult: IResultadoDeConsulta | IResultadoDeConsulta[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(ResultadoDeConsultaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a ResultadoDeConsulta', () => {
      const resultadoDeConsulta = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(resultadoDeConsulta).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ResultadoDeConsulta', () => {
      const resultadoDeConsulta = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(resultadoDeConsulta).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ResultadoDeConsulta', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ResultadoDeConsulta', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ResultadoDeConsulta', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addResultadoDeConsultaToCollectionIfMissing', () => {
      it('should add a ResultadoDeConsulta to an empty array', () => {
        const resultadoDeConsulta: IResultadoDeConsulta = sampleWithRequiredData;
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing([], resultadoDeConsulta);
        expect(expectedResult).toEqual([resultadoDeConsulta]);
      });

      it('should not add a ResultadoDeConsulta to an array that contains it', () => {
        const resultadoDeConsulta: IResultadoDeConsulta = sampleWithRequiredData;
        const resultadoDeConsultaCollection: IResultadoDeConsulta[] = [
          {
            ...resultadoDeConsulta,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing(resultadoDeConsultaCollection, resultadoDeConsulta);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ResultadoDeConsulta to an array that doesn't contain it", () => {
        const resultadoDeConsulta: IResultadoDeConsulta = sampleWithRequiredData;
        const resultadoDeConsultaCollection: IResultadoDeConsulta[] = [sampleWithPartialData];
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing(resultadoDeConsultaCollection, resultadoDeConsulta);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(resultadoDeConsulta);
      });

      it('should add only unique ResultadoDeConsulta to an array', () => {
        const resultadoDeConsultaArray: IResultadoDeConsulta[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const resultadoDeConsultaCollection: IResultadoDeConsulta[] = [sampleWithRequiredData];
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing(resultadoDeConsultaCollection, ...resultadoDeConsultaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const resultadoDeConsulta: IResultadoDeConsulta = sampleWithRequiredData;
        const resultadoDeConsulta2: IResultadoDeConsulta = sampleWithPartialData;
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing([], resultadoDeConsulta, resultadoDeConsulta2);
        expect(expectedResult).toEqual([resultadoDeConsulta, resultadoDeConsulta2]);
      });

      it('should accept null and undefined values', () => {
        const resultadoDeConsulta: IResultadoDeConsulta = sampleWithRequiredData;
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing([], null, resultadoDeConsulta, undefined);
        expect(expectedResult).toEqual([resultadoDeConsulta]);
      });

      it('should return initial array if no ResultadoDeConsulta is added', () => {
        const resultadoDeConsultaCollection: IResultadoDeConsulta[] = [sampleWithRequiredData];
        expectedResult = service.addResultadoDeConsultaToCollectionIfMissing(resultadoDeConsultaCollection, undefined, null);
        expect(expectedResult).toEqual(resultadoDeConsultaCollection);
      });
    });

    describe('compareResultadoDeConsulta', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareResultadoDeConsulta(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 22419 };
        const entity2 = null;

        const compareResult1 = service.compareResultadoDeConsulta(entity1, entity2);
        const compareResult2 = service.compareResultadoDeConsulta(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 22419 };
        const entity2 = { id: 8762 };

        const compareResult1 = service.compareResultadoDeConsulta(entity1, entity2);
        const compareResult2 = service.compareResultadoDeConsulta(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 22419 };
        const entity2 = { id: 22419 };

        const compareResult1 = service.compareResultadoDeConsulta(entity1, entity2);
        const compareResult2 = service.compareResultadoDeConsulta(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
