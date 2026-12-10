import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IFuente } from 'app/entities/fuente/fuente.model';
import { FuenteService } from 'app/entities/fuente/service/fuente.service';
import { IObra } from 'app/entities/obra/obra.model';
import { ObraService } from 'app/entities/obra/service/obra.service';
import { IEdicion } from '../edicion.model';
import { EdicionService } from '../service/edicion.service';

import { EdicionFormService } from './edicion-form.service';
import { EdicionUpdate } from './edicion-update';

describe('Edicion Management Update Component', () => {
  let comp: EdicionUpdate;
  let fixture: ComponentFixture<EdicionUpdate>;
  let activatedRoute: ActivatedRoute;
  let edicionFormService: EdicionFormService;
  let edicionService: EdicionService;
  let obraService: ObraService;
  let fuenteService: FuenteService;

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

    fixture = TestBed.createComponent(EdicionUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    edicionFormService = TestBed.inject(EdicionFormService);
    edicionService = TestBed.inject(EdicionService);
    obraService = TestBed.inject(ObraService);
    fuenteService = TestBed.inject(FuenteService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Obra query and add missing value', () => {
      const edicion: IEdicion = { id: 13868 };
      const obra: IObra = { id: 28688 };
      edicion.obra = obra;

      const obraCollection: IObra[] = [{ id: 28688 }];
      vitest.spyOn(obraService, 'query').mockReturnValue(of(new HttpResponse({ body: obraCollection })));
      const additionalObras = [obra];
      const expectedCollection: IObra[] = [...additionalObras, ...obraCollection];
      vitest.spyOn(obraService, 'addObraToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ edicion });
      comp.ngOnInit();

      expect(obraService.query).toHaveBeenCalled();
      expect(obraService.addObraToCollectionIfMissing).toHaveBeenCalledWith(
        obraCollection,
        ...additionalObras.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.obrasSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Fuente query and add missing value', () => {
      const edicion: IEdicion = { id: 13868 };
      const fuente: IFuente = { id: 2110 };
      edicion.fuente = fuente;

      const fuenteCollection: IFuente[] = [{ id: 2110 }];
      vitest.spyOn(fuenteService, 'query').mockReturnValue(of(new HttpResponse({ body: fuenteCollection })));
      const additionalFuentes = [fuente];
      const expectedCollection: IFuente[] = [...additionalFuentes, ...fuenteCollection];
      vitest.spyOn(fuenteService, 'addFuenteToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ edicion });
      comp.ngOnInit();

      expect(fuenteService.query).toHaveBeenCalled();
      expect(fuenteService.addFuenteToCollectionIfMissing).toHaveBeenCalledWith(
        fuenteCollection,
        ...additionalFuentes.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.fuentesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const edicion: IEdicion = { id: 13868 };
      const obra: IObra = { id: 28688 };
      edicion.obra = obra;
      const fuente: IFuente = { id: 2110 };
      edicion.fuente = fuente;

      activatedRoute.data = of({ edicion });
      comp.ngOnInit();

      expect(comp.obrasSharedCollection()).toContainEqual(obra);
      expect(comp.fuentesSharedCollection()).toContainEqual(fuente);
      expect(comp.edicion).toEqual(edicion);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEdicion>();
      const edicion = { id: 9785 };
      vitest.spyOn(edicionFormService, 'getEdicion').mockReturnValue(edicion);
      vitest.spyOn(edicionService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ edicion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(edicion);
      saveSubject.complete();

      // THEN
      expect(edicionFormService.getEdicion).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(edicionService.update).toHaveBeenCalledWith(expect.objectContaining(edicion));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEdicion>();
      const edicion = { id: 9785 };
      vitest.spyOn(edicionFormService, 'getEdicion').mockReturnValue({ id: null });
      vitest.spyOn(edicionService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ edicion: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(edicion);
      saveSubject.complete();

      // THEN
      expect(edicionFormService.getEdicion).toHaveBeenCalled();
      expect(edicionService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEdicion>();
      const edicion = { id: 9785 };
      vitest.spyOn(edicionService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ edicion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(edicionService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareObra', () => {
      it('should forward to obraService', () => {
        const entity = { id: 28688 };
        const entity2 = { id: 11447 };
        vitest.spyOn(obraService, 'compareObra');
        comp.compareObra(entity, entity2);
        expect(obraService.compareObra).toHaveBeenCalledWith(entity, entity2);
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
  });
});
