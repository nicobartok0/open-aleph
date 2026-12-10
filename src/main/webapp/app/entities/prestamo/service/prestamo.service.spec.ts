import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IPrestamo } from '../prestamo.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../prestamo.test-samples';

import { PrestamoService, RestPrestamo } from './prestamo.service';

const requireRestSample: RestPrestamo = {
  ...sampleWithRequiredData,
  prestadoEn: sampleWithRequiredData.prestadoEn?.toJSON(),
  venceEn: sampleWithRequiredData.venceEn?.toJSON(),
  devueltoEn: sampleWithRequiredData.devueltoEn?.toJSON(),
};

describe('Prestamo Service', () => {
  let service: PrestamoService;
  let httpMock: HttpTestingController;
  let expectedResult: IPrestamo | IPrestamo[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(PrestamoService);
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

    it('should create a Prestamo', () => {
      const prestamo = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(prestamo).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Prestamo', () => {
      const prestamo = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(prestamo).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Prestamo', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Prestamo', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Prestamo', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addPrestamoToCollectionIfMissing', () => {
      it('should add a Prestamo to an empty array', () => {
        const prestamo: IPrestamo = sampleWithRequiredData;
        expectedResult = service.addPrestamoToCollectionIfMissing([], prestamo);
        expect(expectedResult).toEqual([prestamo]);
      });

      it('should not add a Prestamo to an array that contains it', () => {
        const prestamo: IPrestamo = sampleWithRequiredData;
        const prestamoCollection: IPrestamo[] = [
          {
            ...prestamo,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addPrestamoToCollectionIfMissing(prestamoCollection, prestamo);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Prestamo to an array that doesn't contain it", () => {
        const prestamo: IPrestamo = sampleWithRequiredData;
        const prestamoCollection: IPrestamo[] = [sampleWithPartialData];
        expectedResult = service.addPrestamoToCollectionIfMissing(prestamoCollection, prestamo);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(prestamo);
      });

      it('should add only unique Prestamo to an array', () => {
        const prestamoArray: IPrestamo[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const prestamoCollection: IPrestamo[] = [sampleWithRequiredData];
        expectedResult = service.addPrestamoToCollectionIfMissing(prestamoCollection, ...prestamoArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const prestamo: IPrestamo = sampleWithRequiredData;
        const prestamo2: IPrestamo = sampleWithPartialData;
        expectedResult = service.addPrestamoToCollectionIfMissing([], prestamo, prestamo2);
        expect(expectedResult).toEqual([prestamo, prestamo2]);
      });

      it('should accept null and undefined values', () => {
        const prestamo: IPrestamo = sampleWithRequiredData;
        expectedResult = service.addPrestamoToCollectionIfMissing([], null, prestamo, undefined);
        expect(expectedResult).toEqual([prestamo]);
      });

      it('should return initial array if no Prestamo is added', () => {
        const prestamoCollection: IPrestamo[] = [sampleWithRequiredData];
        expectedResult = service.addPrestamoToCollectionIfMissing(prestamoCollection, undefined, null);
        expect(expectedResult).toEqual(prestamoCollection);
      });
    });

    describe('comparePrestamo', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.comparePrestamo(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 4660 };
        const entity2 = null;

        const compareResult1 = service.comparePrestamo(entity1, entity2);
        const compareResult2 = service.comparePrestamo(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 4660 };
        const entity2 = { id: 6121 };

        const compareResult1 = service.comparePrestamo(entity1, entity2);
        const compareResult2 = service.comparePrestamo(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 4660 };
        const entity2 = { id: 4660 };

        const compareResult1 = service.comparePrestamo(entity1, entity2);
        const compareResult2 = service.comparePrestamo(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
