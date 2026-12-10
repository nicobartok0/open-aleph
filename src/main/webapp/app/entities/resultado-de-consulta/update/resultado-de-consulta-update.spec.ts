import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IConsulta } from 'app/entities/consulta/consulta.model';
import { ConsultaService } from 'app/entities/consulta/service/consulta.service';
import { IFuente } from 'app/entities/fuente/fuente.model';
import { FuenteService } from 'app/entities/fuente/service/fuente.service';
import { IObra } from 'app/entities/obra/obra.model';
import { ObraService } from 'app/entities/obra/service/obra.service';
import { IResultadoDeConsulta } from '../resultado-de-consulta.model';
import { ResultadoDeConsultaService } from '../service/resultado-de-consulta.service';

import { ResultadoDeConsultaFormService } from './resultado-de-consulta-form.service';
import { ResultadoDeConsultaUpdate } from './resultado-de-consulta-update';

describe('ResultadoDeConsulta Management Update Component', () => {
  let comp: ResultadoDeConsultaUpdate;
  let fixture: ComponentFixture<ResultadoDeConsultaUpdate>;
  let activatedRoute: ActivatedRoute;
  let resultadoDeConsultaFormService: ResultadoDeConsultaFormService;
  let resultadoDeConsultaService: ResultadoDeConsultaService;
  let consultaService: ConsultaService;
  let fuenteService: FuenteService;
  let obraService: ObraService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(ResultadoDeConsultaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    resultadoDeConsultaFormService = TestBed.inject(ResultadoDeConsultaFormService);
    resultadoDeConsultaService = TestBed.inject(ResultadoDeConsultaService);
    consultaService = TestBed.inject(ConsultaService);
    fuenteService = TestBed.inject(FuenteService);
    obraService = TestBed.inject(ObraService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Consulta query and add missing value', () => {
      const resultadoDeConsulta: IResultadoDeConsulta = { id: 8762 };
      const consulta: IConsulta = { id: 14690 };
      resultadoDeConsulta.consulta = consulta;

      const consultaCollection: IConsulta[] = [{ id: 14690 }];
      vitest.spyOn(consultaService, 'query').mockReturnValue(of(new HttpResponse({ body: consultaCollection })));
      const additionalConsultas = [consulta];
      const expectedCollection: IConsulta[] = [...additionalConsultas, ...consultaCollection];
      vitest.spyOn(consultaService, 'addConsultaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ resultadoDeConsulta });
      comp.ngOnInit();

      expect(consultaService.query).toHaveBeenCalled();
      expect(consultaService.addConsultaToCollectionIfMissing).toHaveBeenCalledWith(
        consultaCollection,
        ...additionalConsultas.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.consultasSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Fuente query and add missing value', () => {
      const resultadoDeConsulta: IResultadoDeConsulta = { id: 8762 };
      const fuente: IFuente = { id: 2110 };
      resultadoDeConsulta.fuente = fuente;

      const fuenteCollection: IFuente[] = [{ id: 2110 }];
      vitest.spyOn(fuenteService, 'query').mockReturnValue(of(new HttpResponse({ body: fuenteCollection })));
      const additionalFuentes = [fuente];
      const expectedCollection: IFuente[] = [...additionalFuentes, ...fuenteCollection];
      vitest.spyOn(fuenteService, 'addFuenteToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ resultadoDeConsulta });
      comp.ngOnInit();

      expect(fuenteService.query).toHaveBeenCalled();
      expect(fuenteService.addFuenteToCollectionIfMissing).toHaveBeenCalledWith(
        fuenteCollection,
        ...additionalFuentes.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.fuentesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Obra query and add missing value', () => {
      const resultadoDeConsulta: IResultadoDeConsulta = { id: 8762 };
      const obra: IObra = { id: 28688 };
      resultadoDeConsulta.obra = obra;

      const obraCollection: IObra[] = [{ id: 28688 }];
      vitest.spyOn(obraService, 'query').mockReturnValue(of(new HttpResponse({ body: obraCollection })));
      const additionalObras = [obra];
      const expectedCollection: IObra[] = [...additionalObras, ...obraCollection];
      vitest.spyOn(obraService, 'addObraToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ resultadoDeConsulta });
      comp.ngOnInit();

      expect(obraService.query).toHaveBeenCalled();
      expect(obraService.addObraToCollectionIfMissing).toHaveBeenCalledWith(
        obraCollection,
        ...additionalObras.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.obrasSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const resultadoDeConsulta: IResultadoDeConsulta = { id: 8762 };
      const consulta: IConsulta = { id: 14690 };
      resultadoDeConsulta.consulta = consulta;
      const fuente: IFuente = { id: 2110 };
      resultadoDeConsulta.fuente = fuente;
      const obra: IObra = { id: 28688 };
      resultadoDeConsulta.obra = obra;

      activatedRoute.data = of({ resultadoDeConsulta });
      comp.ngOnInit();

      expect(comp.consultasSharedCollection()).toContainEqual(consulta);
      expect(comp.fuentesSharedCollection()).toContainEqual(fuente);
      expect(comp.obrasSharedCollection()).toContainEqual(obra);
      expect(comp.resultadoDeConsulta).toEqual(resultadoDeConsulta);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IResultadoDeConsulta>();
      const resultadoDeConsulta = { id: 22419 };
      vitest.spyOn(resultadoDeConsultaFormService, 'getResultadoDeConsulta').mockReturnValue(resultadoDeConsulta);
      vitest.spyOn(resultadoDeConsultaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ resultadoDeConsulta });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(resultadoDeConsulta);
      saveSubject.complete();

      // THEN
      expect(resultadoDeConsultaFormService.getResultadoDeConsulta).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(resultadoDeConsultaService.update).toHaveBeenCalledWith(expect.objectContaining(resultadoDeConsulta));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IResultadoDeConsulta>();
      const resultadoDeConsulta = { id: 22419 };
      vitest.spyOn(resultadoDeConsultaFormService, 'getResultadoDeConsulta').mockReturnValue({ id: null });
      vitest.spyOn(resultadoDeConsultaService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ resultadoDeConsulta: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(resultadoDeConsulta);
      saveSubject.complete();

      // THEN
      expect(resultadoDeConsultaFormService.getResultadoDeConsulta).toHaveBeenCalled();
      expect(resultadoDeConsultaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IResultadoDeConsulta>();
      const resultadoDeConsulta = { id: 22419 };
      vitest.spyOn(resultadoDeConsultaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ resultadoDeConsulta });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(resultadoDeConsultaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareConsulta', () => {
      it('should forward to consultaService', () => {
        const entity = { id: 14690 };
        const entity2 = { id: 30087 };
        vitest.spyOn(consultaService, 'compareConsulta');
        comp.compareConsulta(entity, entity2);
        expect(consultaService.compareConsulta).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareFuente', () => {
      it('should forward to fuenteService', () => {
        const entity = { id: 2110 };
        const entity2 = { id: 20339 };
        vitest.spyOn(fuenteService, 'compareFuente');
        comp.compareFuente(entity, entity2);
        expect(fuenteService.compareFuente).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareObra', () => {
      it('should forward to obraService', () => {
        const entity = { id: 28688 };
        const entity2 = { id: 11447 };
        vitest.spyOn(obraService, 'compareObra');
        comp.compareObra(entity, entity2);
        expect(obraService.compareObra).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
