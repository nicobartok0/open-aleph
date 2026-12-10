import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../fuente.test-samples';

import { FuenteFormService } from './fuente-form.service';

describe('Fuente Form Service', () => {
  let service: FuenteFormService;

  beforeEach(() => {
    service = TestBed.inject(FuenteFormService);
  });

  describe('Service methods', () => {
    describe('createFuenteFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createFuenteFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombre: expect.any(Object),
            tipo: expect.any(Object),
            apiUrl: expect.any(Object),
            activa: expect.any(Object),
            timeoutMs: expect.any(Object),
          }),
        );
      });

      it('passing IFuente should create a new form with FormGroup', () => {
        const formGroup = service.createFuenteFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nombre: expect.any(Object),
            tipo: expect.any(Object),
            apiUrl: expect.any(Object),
            activa: expect.any(Object),
            timeoutMs: expect.any(Object),
          }),
        );
      });
    });

    describe('getFuente', () => {
      it('should return NewFuente for default Fuente initial value', () => {
        const formGroup = service.createFuenteFormGroup(sampleWithNewData);

        const fuente = service.getFuente(formGroup);

        expect(fuente).toMatchObject(sampleWithNewData);
      });

      it('should return NewFuente for empty Fuente initial value', () => {
        const formGroup = service.createFuenteFormGroup();

        const fuente = service.getFuente(formGroup);

        expect(fuente).toMatchObject({});
      });

      it('should return IFuente', () => {
        const formGroup = service.createFuenteFormGroup(sampleWithRequiredData);

        const fuente = service.getFuente(formGroup);

        expect(fuente).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IFuente should not enable id FormControl', () => {
        const formGroup = service.createFuenteFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewFuente should disable id FormControl', () => {
        const formGroup = service.createFuenteFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
