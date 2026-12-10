import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IObra } from 'app/entities/obra/obra.model';
import { ObraService } from 'app/entities/obra/service/obra.service';
import { IAutor } from '../autor.model';
import { AutorService } from '../service/autor.service';

import { AutorFormService } from './autor-form.service';
import { AutorUpdate } from './autor-update';

describe('Autor Management Update Component', () => {
  let comp: AutorUpdate;
  let fixture: ComponentFixture<AutorUpdate>;
  let activatedRoute: ActivatedRoute;
  let autorFormService: AutorFormService;
  let autorService: AutorService;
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

    fixture = TestBed.createComponent(AutorUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    autorFormService = TestBed.inject(AutorFormService);
    autorService = TestBed.inject(AutorService);
    obraService = TestBed.inject(ObraService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Obra query and add missing value', () => {
      const autor: IAutor = { id: 27814 };
      const obras: IObra[] = [{ id: 28688 }];
      autor.obras = obras;

      const obraCollection: IObra[] = [{ id: 28688 }];
      vitest.spyOn(obraService, 'query').mockReturnValue(of(new HttpResponse({ body: obraCollection })));
      const additionalObras = [...obras];
      const expectedCollection: IObra[] = [...additionalObras, ...obraCollection];
      vitest.spyOn(obraService, 'addObraToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ autor });
      comp.ngOnInit();

      expect(obraService.query).toHaveBeenCalled();
      expect(obraService.addObraToCollectionIfMissing).toHaveBeenCalledWith(
        obraCollection,
        ...additionalObras.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.obrasSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const autor: IAutor = { id: 27814 };
      const obra: IObra = { id: 28688 };
      autor.obras = [obra];

      activatedRoute.data = of({ autor });
      comp.ngOnInit();

      expect(comp.obrasSharedCollection()).toContainEqual(obra);
      expect(comp.autor).toEqual(autor);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAutor>();
      const autor = { id: 29313 };
      vitest.spyOn(autorFormService, 'getAutor').mockReturnValue(autor);
      vitest.spyOn(autorService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ autor });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(autor);
      saveSubject.complete();

      // THEN
      expect(autorFormService.getAutor).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(autorService.update).toHaveBeenCalledWith(expect.objectContaining(autor));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAutor>();
      const autor = { id: 29313 };
      vitest.spyOn(autorFormService, 'getAutor').mockReturnValue({ id: null });
      vitest.spyOn(autorService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ autor: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(autor);
      saveSubject.complete();

      // THEN
      expect(autorFormService.getAutor).toHaveBeenCalled();
      expect(autorService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAutor>();
      const autor = { id: 29313 };
      vitest.spyOn(autorService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ autor });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(autorService.update).toHaveBeenCalled();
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
  });
});
