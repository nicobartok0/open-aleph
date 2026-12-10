import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IAutor } from 'app/entities/autor/autor.model';
import { AutorService } from 'app/entities/autor/service/autor.service';
import { IObra } from '../obra.model';
import { ObraService } from '../service/obra.service';

import { ObraFormService } from './obra-form.service';
import { ObraUpdate } from './obra-update';

describe('Obra Management Update Component', () => {
  let comp: ObraUpdate;
  let fixture: ComponentFixture<ObraUpdate>;
  let activatedRoute: ActivatedRoute;
  let obraFormService: ObraFormService;
  let obraService: ObraService;
  let autorService: AutorService;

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

    fixture = TestBed.createComponent(ObraUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    obraFormService = TestBed.inject(ObraFormService);
    obraService = TestBed.inject(ObraService);
    autorService = TestBed.inject(AutorService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Autor query and add missing value', () => {
      const obra: IObra = { id: 11447 };
      const autors: IAutor[] = [{ id: 29313 }];
      obra.autors = autors;

      const autorCollection: IAutor[] = [{ id: 29313 }];
      vitest.spyOn(autorService, 'query').mockReturnValue(of(new HttpResponse({ body: autorCollection })));
      const additionalAutors = [...autors];
      const expectedCollection: IAutor[] = [...additionalAutors, ...autorCollection];
      vitest.spyOn(autorService, 'addAutorToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ obra });
      comp.ngOnInit();

      expect(autorService.query).toHaveBeenCalled();
      expect(autorService.addAutorToCollectionIfMissing).toHaveBeenCalledWith(
        autorCollection,
        ...additionalAutors.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.autorsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const obra: IObra = { id: 11447 };
      const autor: IAutor = { id: 29313 };
      obra.autors = [autor];

      activatedRoute.data = of({ obra });
      comp.ngOnInit();

      expect(comp.autorsSharedCollection()).toContainEqual(autor);
      expect(comp.obra).toEqual(obra);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IObra>();
      const obra = { id: 28688 };
      vitest.spyOn(obraFormService, 'getObra').mockReturnValue(obra);
      vitest.spyOn(obraService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ obra });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(obra);
      saveSubject.complete();

      // THEN
      expect(obraFormService.getObra).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(obraService.update).toHaveBeenCalledWith(expect.objectContaining(obra));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IObra>();
      const obra = { id: 28688 };
      vitest.spyOn(obraFormService, 'getObra').mockReturnValue({ id: null });
      vitest.spyOn(obraService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ obra: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(obra);
      saveSubject.complete();

      // THEN
      expect(obraFormService.getObra).toHaveBeenCalled();
      expect(obraService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IObra>();
      const obra = { id: 28688 };
      vitest.spyOn(obraService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ obra });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(obraService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareAutor', () => {
      it('should forward to autorService', () => {
        const entity = { id: 29313 };
        const entity2 = { id: 27814 };
        vitest.spyOn(autorService, 'compareAutor');
        comp.compareAutor(entity, entity2);
        expect(autorService.compareAutor).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
