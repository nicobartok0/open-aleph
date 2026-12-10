import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IFuente } from '../fuente.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../fuente.test-samples';

import { FuenteService } from './fuente.service';

const requireRestSample: IFuente = {
  ...sampleWithRequiredData,
};

describe('Fuente Service', () => {
  let service: FuenteService;
  let httpMock: HttpTestingController;
  let expectedResult: IFuente | IFuente[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(FuenteService);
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

    it('should create a Fuente', () => {
      const fuente = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(fuente).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Fuente', () => {
      const fuente = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(fuente).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Fuente', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Fuente', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Fuente', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addFuenteToCollectionIfMissing', () => {
      it('should add a Fuente to an empty array', () => {
        const fuente: IFuente = sampleWithRequiredData;
        expectedResult = service.addFuenteToCollectionIfMissing([], fuente);
        expect(expectedResult).toEqual([fuente]);
      });

      it('should not add a Fuente to an array that contains it', () => {
        const fuente: IFuente = sampleWithRequiredData;
        const fuenteCollection: IFuente[] = [
          {
            ...fuente,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addFuenteToCollectionIfMissing(fuenteCollection, fuente);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Fuente to an array that doesn't contain it", () => {
        const fuente: IFuente = sampleWithRequiredData;
        const fuenteCollection: IFuente[] = [sampleWithPartialData];
        expectedResult = service.addFuenteToCollectionIfMissing(fuenteCollection, fuente);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(fuente);
      });

      it('should add only unique Fuente to an array', () => {
        const fuenteArray: IFuente[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const fuenteCollection: IFuente[] = [sampleWithRequiredData];
        expectedResult = service.addFuenteToCollectionIfMissing(fuenteCollection, ...fuenteArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const fuente: IFuente = sampleWithRequiredData;
        const fuente2: IFuente = sampleWithPartialData;
        expectedResult = service.addFuenteToCollectionIfMissing([], fuente, fuente2);
        expect(expectedResult).toEqual([fuente, fuente2]);
      });

      it('should accept null and undefined values', () => {
        const fuente: IFuente = sampleWithRequiredData;
        expectedResult = service.addFuenteToCollectionIfMissing([], null, fuente, undefined);
        expect(expectedResult).toEqual([fuente]);
      });

      it('should return initial array if no Fuente is added', () => {
        const fuenteCollection: IFuente[] = [sampleWithRequiredData];
        expectedResult = service.addFuenteToCollectionIfMissing(fuenteCollection, undefined, null);
        expect(expectedResult).toEqual(fuenteCollection);
      });
    });

    describe('compareFuente', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareFuente(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 2110 };
        const entity2 = null;

        const compareResult1 = service.compareFuente(entity1, entity2);
        const compareResult2 = service.compareFuente(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 2110 };
        const entity2 = { id: 20339 };

        const compareResult1 = service.compareFuente(entity1, entity2);
        const compareResult2 = service.compareFuente(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 2110 };
        const entity2 = { id: 2110 };

        const compareResult1 = service.compareFuente(entity1, entity2);
        const compareResult2 = service.compareFuente(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
