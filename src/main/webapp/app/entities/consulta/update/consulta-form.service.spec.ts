import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../consulta.test-samples';

import { ConsultaFormService } from './consulta-form.service';

describe('Consulta Form Service', () => {
  let service: ConsultaFormService;

  beforeEach(() => {
    service = TestBed.inject(ConsultaFormService);
  });

  describe('Service methods', () => {
    describe('createConsultaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createConsultaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            termino: expect.any(Object),
            ejecutadaEn: expect.any(Object),
            duracionMs: expect.any(Object),
            cantidadTotal: expect.any(Object),
            cantidadFusionada: expect.any(Object),
            exito: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });

      it('passing IConsulta should create a new form with FormGroup', () => {
        const formGroup = service.createConsultaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            termino: expect.any(Object),
            ejecutadaEn: expect.any(Object),
            duracionMs: expect.any(Object),
            cantidadTotal: expect.any(Object),
            cantidadFusionada: expect.any(Object),
            exito: expect.any(Object),
            usuario: expect.any(Object),
          }),
        );
      });
    });

    describe('getConsulta', () => {
      it('should return NewConsulta for default Consulta initial value', () => {
        const formGroup = service.createConsultaFormGroup(sampleWithNewData);

        const consulta = service.getConsulta(formGroup);

        expect(consulta).toMatchObject(sampleWithNewData);
      });

      it('should return NewConsulta for empty Consulta initial value', () => {
        const formGroup = service.createConsultaFormGroup();

        const consulta = service.getConsulta(formGroup);

        expect(consulta).toMatchObject({});
      });

      it('should return IConsulta', () => {
        const formGroup = service.createConsultaFormGroup(sampleWithRequiredData);

        const consulta = service.getConsulta(formGroup);

        expect(consulta).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IConsulta should not enable id FormControl', () => {
        const formGroup = service.createConsultaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewConsulta should disable id FormControl', () => {
        const formGroup = service.createConsultaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
