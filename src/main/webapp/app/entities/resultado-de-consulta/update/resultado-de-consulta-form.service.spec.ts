import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../resultado-de-consulta.test-samples';

import { ResultadoDeConsultaFormService } from './resultado-de-consulta-form.service';

describe('ResultadoDeConsulta Form Service', () => {
  let service: ResultadoDeConsultaFormService;

  beforeEach(() => {
    service = TestBed.inject(ResultadoDeConsultaFormService);
  });

  describe('Service methods', () => {
    describe('createResultadoDeConsultaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            idRemoto: expect.any(Object),
            tituloCrudo: expect.any(Object),
            autorCrudo: expect.any(Object),
            anioCrudo: expect.any(Object),
            puntaje: expect.any(Object),
            consulta: expect.any(Object),
            fuente: expect.any(Object),
            obra: expect.any(Object),
          }),
        );
      });

      it('passing IResultadoDeConsulta should create a new form with FormGroup', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            idRemoto: expect.any(Object),
            tituloCrudo: expect.any(Object),
            autorCrudo: expect.any(Object),
            anioCrudo: expect.any(Object),
            puntaje: expect.any(Object),
            consulta: expect.any(Object),
            fuente: expect.any(Object),
            obra: expect.any(Object),
          }),
        );
      });
    });

    describe('getResultadoDeConsulta', () => {
      it('should return NewResultadoDeConsulta for default ResultadoDeConsulta initial value', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup(sampleWithNewData);

        const resultadoDeConsulta = service.getResultadoDeConsulta(formGroup);

        expect(resultadoDeConsulta).toMatchObject(sampleWithNewData);
      });

      it('should return NewResultadoDeConsulta for empty ResultadoDeConsulta initial value', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup();

        const resultadoDeConsulta = service.getResultadoDeConsulta(formGroup);

        expect(resultadoDeConsulta).toMatchObject({});
      });

      it('should return IResultadoDeConsulta', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup(sampleWithRequiredData);

        const resultadoDeConsulta = service.getResultadoDeConsulta(formGroup);

        expect(resultadoDeConsulta).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IResultadoDeConsulta should not enable id FormControl', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewResultadoDeConsulta should disable id FormControl', () => {
        const formGroup = service.createResultadoDeConsultaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
