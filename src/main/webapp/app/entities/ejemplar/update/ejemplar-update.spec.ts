import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEdicion } from 'app/entities/edicion/edicion.model';
import { EdicionService } from 'app/entities/edicion/service/edicion.service';
import { IEjemplar } from '../ejemplar.model';
import { EjemplarService } from '../service/ejemplar.service';

import { EjemplarFormService } from './ejemplar-form.service';
import { EjemplarUpdate } from './ejemplar-update';

describe('Ejemplar Management Update Component', () => {
  let comp: EjemplarUpdate;
  let fixture: ComponentFixture<EjemplarUpdate>;
  let activatedRoute: ActivatedRoute;
  let ejemplarFormService: EjemplarFormService;
  let ejemplarService: EjemplarService;
  let edicionService: EdicionService;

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

    fixture = TestBed.createComponent(EjemplarUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    ejemplarFormService = TestBed.inject(EjemplarFormService);
    ejemplarService = TestBed.inject(EjemplarService);
    edicionService = TestBed.inject(EdicionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Edicion query and add missing value', () => {
      const ejemplar: IEjemplar = { id: 10864 };
      const edicion: IEdicion = { id: 9785 };
      ejemplar.edicion = edicion;

      const edicionCollection: IEdicion[] = [{ id: 9785 }];
      vitest.spyOn(edicionService, 'query').mockReturnValue(of(new HttpResponse({ body: edicionCollection })));
      const additionalEdicions = [edicion];
      const expectedCollection: IEdicion[] = [...additionalEdicions, ...edicionCollection];
      vitest.spyOn(edicionService, 'addEdicionToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ ejemplar });
      comp.ngOnInit();

      expect(edicionService.query).toHaveBeenCalled();
      expect(edicionService.addEdicionToCollectionIfMissing).toHaveBeenCalledWith(
        edicionCollection,
        ...additionalEdicions.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.edicionsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const ejemplar: IEjemplar = { id: 10864 };
      const edicion: IEdicion = { id: 9785 };
      ejemplar.edicion = edicion;

      activatedRoute.data = of({ ejemplar });
      comp.ngOnInit();

      expect(comp.edicionsSharedCollection()).toContainEqual(edicion);
      expect(comp.ejemplar).toEqual(ejemplar);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEjemplar>();
      const ejemplar = { id: 16257 };
      vitest.spyOn(ejemplarFormService, 'getEjemplar').mockReturnValue(ejemplar);
      vitest.spyOn(ejemplarService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ejemplar });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(ejemplar);
      saveSubject.complete();

      // THEN
      expect(ejemplarFormService.getEjemplar).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(ejemplarService.update).toHaveBeenCalledWith(expect.objectContaining(ejemplar));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IEjemplar>();
      const ejemplar = { id: 16257 };
      vitest.spyOn(ejemplarFormService, 'getEjemplar').mockReturnValue({ id: null });
      vitest.spyOn(ejemplarService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ejemplar: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(ejemplar);
      saveSubject.complete();

      // THEN
      expect(ejemplarFormService.getEjemplar).toHaveBeenCalled();
      expect(ejemplarService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IEjemplar>();
      const ejemplar = { id: 16257 };
      vitest.spyOn(ejemplarService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ ejemplar });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(ejemplarService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareEdicion', () => {
      it('should forward to edicionService', () => {
        const entity = { id: 9785 };
        const entity2 = { id: 13868 };
        vitest.spyOn(edicionService, 'compareEdicion');
        comp.compareEdicion(entity, entity2);
        expect(edicionService.compareEdicion).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
