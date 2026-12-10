import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../edicion.test-samples';

import { EdicionFormService } from './edicion-form.service';

describe('Edicion Form Service', () => {
  let service: EdicionFormService;

  beforeEach(() => {
    service = TestBed.inject(EdicionFormService);
  });

  describe('Service methods', () => {
    describe('createEdicionFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createEdicionFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            isbn: expect.any(Object),
            editorial: expect.any(Object),
            anioEdicion: expect.any(Object),
            paginas: expect.any(Object),
            idioma: expect.any(Object),
            idRemoto: expect.any(Object),
            enlaceLectura: expect.any(Object),
            formatoLectura: expect.any(Object),
            obra: expect.any(Object),
            fuente: expect.any(Object),
          }),
        );
      });

      it('passing IEdicion should create a new form with FormGroup', () => {
        const formGroup = service.createEdicionFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            isbn: expect.any(Object),
            editorial: expect.any(Object),
            anioEdicion: expect.any(Object),
            paginas: expect.any(Object),
            idioma: expect.any(Object),
            idRemoto: expect.any(Object),
            enlaceLectura: expect.any(Object),
            formatoLectura: expect.any(Object),
            obra: expect.any(Object),
            fuente: expect.any(Object),
          }),
        );
      });
    });

    describe('getEdicion', () => {
      it('should return NewEdicion for default Edicion initial value', () => {
        const formGroup = service.createEdicionFormGroup(sampleWithNewData);

        const edicion = service.getEdicion(formGroup);

        expect(edicion).toMatchObject(sampleWithNewData);
      });

      it('should return NewEdicion for empty Edicion initial value', () => {
        const formGroup = service.createEdicionFormGroup();

        const edicion = service.getEdicion(formGroup);

        expect(edicion).toMatchObject({});
      });

      it('should return IEdicion', () => {
        const formGroup = service.createEdicionFormGroup(sampleWithRequiredData);

        const edicion = service.getEdicion(formGroup);

        expect(edicion).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IEdicion should not enable id FormControl', () => {
        const formGroup = service.createEdicionFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewEdicion should disable id FormControl', () => {
        const formGroup = service.createEdicionFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
