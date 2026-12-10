import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IEjemplar } from 'app/entities/ejemplar/ejemplar.model';
import { EjemplarService } from 'app/entities/ejemplar/service/ejemplar.service';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { IPrestamo } from '../prestamo.model';
import { PrestamoService } from '../service/prestamo.service';

import { PrestamoFormService } from './prestamo-form.service';
import { PrestamoUpdate } from './prestamo-update';

describe('Prestamo Management Update Component', () => {
  let comp: PrestamoUpdate;
  let fixture: ComponentFixture<PrestamoUpdate>;
  let activatedRoute: ActivatedRoute;
  let prestamoFormService: PrestamoFormService;
  let prestamoService: PrestamoService;
  let ejemplarService: EjemplarService;
  let userService: UserService;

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

    fixture = TestBed.createComponent(PrestamoUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    prestamoFormService = TestBed.inject(PrestamoFormService);
    prestamoService = TestBed.inject(PrestamoService);
    ejemplarService = TestBed.inject(EjemplarService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call Ejemplar query and add missing value', () => {
      const prestamo: IPrestamo = { id: 6121 };
      const ejemplar: IEjemplar = { id: 16257 };
      prestamo.ejemplar = ejemplar;

      const ejemplarCollection: IEjemplar[] = [{ id: 16257 }];
      vitest.spyOn(ejemplarService, 'query').mockReturnValue(of(new HttpResponse({ body: ejemplarCollection })));
      const additionalEjemplars = [ejemplar];
      const expectedCollection: IEjemplar[] = [...additionalEjemplars, ...ejemplarCollection];
      vitest.spyOn(ejemplarService, 'addEjemplarToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ prestamo });
      comp.ngOnInit();

      expect(ejemplarService.query).toHaveBeenCalled();
      expect(ejemplarService.addEjemplarToCollectionIfMissing).toHaveBeenCalledWith(
        ejemplarCollection,
        ...additionalEjemplars.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.ejemplarsSharedCollection()).toEqual(expectedCollection);
    });

    it('should call User query and add missing value', () => {
      const prestamo: IPrestamo = { id: 6121 };
      const usuario: IUser = { id: 3944 };
      prestamo.usuario = usuario;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [usuario];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ prestamo });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const prestamo: IPrestamo = { id: 6121 };
      const ejemplar: IEjemplar = { id: 16257 };
      prestamo.ejemplar = ejemplar;
      const usuario: IUser = { id: 3944 };
      prestamo.usuario = usuario;

      activatedRoute.data = of({ prestamo });
      comp.ngOnInit();

      expect(comp.ejemplarsSharedCollection()).toContainEqual(ejemplar);
      expect(comp.usersSharedCollection()).toContainEqual(usuario);
      expect(comp.prestamo).toEqual(prestamo);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPrestamo>();
      const prestamo = { id: 4660 };
      vitest.spyOn(prestamoFormService, 'getPrestamo').mockReturnValue(prestamo);
      vitest.spyOn(prestamoService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ prestamo });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(prestamo);
      saveSubject.complete();

      // THEN
      expect(prestamoFormService.getPrestamo).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(prestamoService.update).toHaveBeenCalledWith(expect.objectContaining(prestamo));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPrestamo>();
      const prestamo = { id: 4660 };
      vitest.spyOn(prestamoFormService, 'getPrestamo').mockReturnValue({ id: null });
      vitest.spyOn(prestamoService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ prestamo: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(prestamo);
      saveSubject.complete();

      // THEN
      expect(prestamoFormService.getPrestamo).toHaveBeenCalled();
      expect(prestamoService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IPrestamo>();
      const prestamo = { id: 4660 };
      vitest.spyOn(prestamoService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ prestamo });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(prestamoService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareEjemplar', () => {
      it('should forward to ejemplarService', () => {
        const entity = { id: 16257 };
        const entity2 = { id: 10864 };
        vitest.spyOn(ejemplarService, 'compareEjemplar');
        comp.compareEjemplar(entity, entity2);
        expect(ejemplarService.compareEjemplar).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareUser', () => {
      it('should forward to userService', () => {
        const entity = { id: 3944 };
        const entity2 = { id: 6275 };
        vitest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
