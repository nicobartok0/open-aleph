import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IEjemplar } from '../ejemplar.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../ejemplar.test-samples';

import { EjemplarService } from './ejemplar.service';

const requireRestSample: IEjemplar = {
  ...sampleWithRequiredData,
};

describe('Ejemplar Service', () => {
  let service: EjemplarService;
  let httpMock: HttpTestingController;
  let expectedResult: IEjemplar | IEjemplar[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(EjemplarService);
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

    it('should create a Ejemplar', () => {
      const ejemplar = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(ejemplar).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Ejemplar', () => {
      const ejemplar = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(ejemplar).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Ejemplar', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Ejemplar', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Ejemplar', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests).toHaveLength(1);
    });

    describe('addEjemplarToCollectionIfMissing', () => {
      it('should add a Ejemplar to an empty array', () => {
        const ejemplar: IEjemplar = sampleWithRequiredData;
        expectedResult = service.addEjemplarToCollectionIfMissing([], ejemplar);
        expect(expectedResult).toEqual([ejemplar]);
      });

      it('should not add a Ejemplar to an array that contains it', () => {
        const ejemplar: IEjemplar = sampleWithRequiredData;
        const ejemplarCollection: IEjemplar[] = [
          {
            ...ejemplar,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addEjemplarToCollectionIfMissing(ejemplarCollection, ejemplar);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Ejemplar to an array that doesn't contain it", () => {
        const ejemplar: IEjemplar = sampleWithRequiredData;
        const ejemplarCollection: IEjemplar[] = [sampleWithPartialData];
        expectedResult = service.addEjemplarToCollectionIfMissing(ejemplarCollection, ejemplar);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(ejemplar);
      });

      it('should add only unique Ejemplar to an array', () => {
        const ejemplarArray: IEjemplar[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const ejemplarCollection: IEjemplar[] = [sampleWithRequiredData];
        expectedResult = service.addEjemplarToCollectionIfMissing(ejemplarCollection, ...ejemplarArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const ejemplar: IEjemplar = sampleWithRequiredData;
        const ejemplar2: IEjemplar = sampleWithPartialData;
        expectedResult = service.addEjemplarToCollectionIfMissing([], ejemplar, ejemplar2);
        expect(expectedResult).toEqual([ejemplar, ejemplar2]);
      });

      it('should accept null and undefined values', () => {
        const ejemplar: IEjemplar = sampleWithRequiredData;
        expectedResult = service.addEjemplarToCollectionIfMissing([], null, ejemplar, undefined);
        expect(expectedResult).toEqual([ejemplar]);
      });

      it('should return initial array if no Ejemplar is added', () => {
        const ejemplarCollection: IEjemplar[] = [sampleWithRequiredData];
        expectedResult = service.addEjemplarToCollectionIfMissing(ejemplarCollection, undefined, null);
        expect(expectedResult).toEqual(ejemplarCollection);
      });
    });

    describe('compareEjemplar', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareEjemplar(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 16257 };
        const entity2 = null;

        const compareResult1 = service.compareEjemplar(entity1, entity2);
        const compareResult2 = service.compareEjemplar(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 16257 };
        const entity2 = { id: 10864 };

        const compareResult1 = service.compareEjemplar(entity1, entity2);
        const compareResult2 = service.compareEjemplar(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 16257 };
        const entity2 = { id: 16257 };

        const compareResult1 = service.compareEjemplar(entity1, entity2);
        const compareResult2 = service.compareEjemplar(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
