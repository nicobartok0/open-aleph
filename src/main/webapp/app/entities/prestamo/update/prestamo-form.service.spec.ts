import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../prestamo.test-samples';

import { PrestamoFormService } from './prestamo-form.service';

describe('Prestamo Form Service', () => {
  let service: PrestamoFormService;

  beforeEach(() => {
    service = TestBed.inject(PrestamoFormService);
  });

  describe('Service methods', () => {
    describe('createPrestamoFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPrestamoFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            prestadoEn: expect.any(Object),
            venceEn: expect.any(Object),
            devueltoEn: expect.any(Object),
            notas: expect.any(Object),
            ejemplar: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });

      it('passing IPrestamo should create a new form with FormGroup', () => {
        const formGroup = service.createPrestamoFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            prestadoEn: expect.any(Object),
            venceEn: expect.any(Object),
            devueltoEn: expect.any(Object),
            notas: expect.any(Object),
            ejemplar: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });
    });

    describe('getPrestamo', () => {
      it('should return NewPrestamo for default Prestamo initial value', () => {
        const formGroup = service.createPrestamoFormGroup(sampleWithNewData);

        const prestamo = service.getPrestamo(formGroup);

        expect(prestamo).toMatchObject(sampleWithNewData);
      });

      it('should return NewPrestamo for empty Prestamo initial value', () => {
        const formGroup = service.createPrestamoFormGroup();

        const prestamo = service.getPrestamo(formGroup);

        expect(prestamo).toMatchObject({});
      });

      it('should return IPrestamo', () => {
        const formGroup = service.createPrestamoFormGroup(sampleWithRequiredData);

        const prestamo = service.getPrestamo(formGroup);

        expect(prestamo).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPrestamo should not enable id FormControl', () => {
        const formGroup = service.createPrestamoFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPrestamo should disable id FormControl', () => {
        const formGroup = service.createPrestamoFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
