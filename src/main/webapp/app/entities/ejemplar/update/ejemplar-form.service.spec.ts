import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../ejemplar.test-samples';

import { EjemplarFormService } from './ejemplar-form.service';

describe('Ejemplar Form Service', () => {
  let service: EjemplarFormService;

  beforeEach(() => {
    service = TestBed.inject(EjemplarFormService);
  });

  describe('Service methods', () => {
    describe('createEjemplarFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createEjemplarFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoBarras: expect.any(Object),
            estado: expect.any(Object),
            ubicacion: expect.any(Object),
            edicion: expect.any(Object),
          }),
        );
      });

      it('passing IEjemplar should create a new form with FormGroup', () => {
        const formGroup = service.createEjemplarFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            codigoBarras: expect.any(Object),
            estado: expect.any(Object),
            ubicacion: expect.any(Object),
            edicion: expect.any(Object),
          }),
        );
      });
    });

    describe('getEjemplar', () => {
      it('should return NewEjemplar for default Ejemplar initial value', () => {
        const formGroup = service.createEjemplarFormGroup(sampleWithNewData);

        const ejemplar = service.getEjemplar(formGroup);

        expect(ejemplar).toMatchObject(sampleWithNewData);
      });

      it('should return NewEjemplar for empty Ejemplar initial value', () => {
        const formGroup = service.createEjemplarFormGroup();

        const ejemplar = service.getEjemplar(formGroup);

        expect(ejemplar).toMatchObject({});
      });

      it('should return IEjemplar', () => {
        const formGroup = service.createEjemplarFormGroup(sampleWithRequiredData);

        const ejemplar = service.getEjemplar(formGroup);

        expect(ejemplar).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IEjemplar should not enable id FormControl', () => {
        const formGroup = service.createEjemplarFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewEjemplar should disable id FormControl', () => {
        const formGroup = service.createEjemplarFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
