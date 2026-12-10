import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IFuente } from '../fuente.model';
import { FuenteService } from '../service/fuente.service';

import { FuenteFormService } from './fuente-form.service';
import { FuenteUpdate } from './fuente-update';

describe('Fuente Management Update Component', () => {
  let comp: FuenteUpdate;
  let fixture: ComponentFixture<FuenteUpdate>;
  let activatedRoute: ActivatedRoute;
  let fuenteFormService: FuenteFormService;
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

    fixture = TestBed.createComponent(FuenteUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    fuenteFormService = TestBed.inject(FuenteFormService);
    fuenteService = TestBed.inject(FuenteService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const fuente: IFuente = { id: 20339 };

      activatedRoute.data = of({ fuente });
      comp.ngOnInit();

      expect(comp.fuente).toEqual(fuente);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IFuente>();
      const fuente = { id: 2110 };
      vitest.spyOn(fuenteFormService, 'getFuente').mockReturnValue(fuente);
      vitest.spyOn(fuenteService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ fuente });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(fuente);
      saveSubject.complete();

      // THEN
      expect(fuenteFormService.getFuente).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(fuenteService.update).toHaveBeenCalledWith(expect.objectContaining(fuente));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IFuente>();
      const fuente = { id: 2110 };
      vitest.spyOn(fuenteFormService, 'getFuente').mockReturnValue({ id: null });
      vitest.spyOn(fuenteService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ fuente: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(fuente);
      saveSubject.complete();

      // THEN
      expect(fuenteFormService.getFuente).toHaveBeenCalled();
      expect(fuenteService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IFuente>();
      const fuente = { id: 2110 };
      vitest.spyOn(fuenteService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ fuente });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(fuenteService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
