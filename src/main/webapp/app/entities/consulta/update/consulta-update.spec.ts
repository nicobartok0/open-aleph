import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { provideTranslateService } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { IConsulta } from '../consulta.model';
import { ConsultaService } from '../service/consulta.service';

import { ConsultaFormService } from './consulta-form.service';
import { ConsultaUpdate } from './consulta-update';

describe('Consulta Management Update Component', () => {
  let comp: ConsultaUpdate;
  let fixture: ComponentFixture<ConsultaUpdate>;
  let activatedRoute: ActivatedRoute;
  let consultaFormService: ConsultaFormService;
  let consultaService: ConsultaService;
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

    fixture = TestBed.createComponent(ConsultaUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    consultaFormService = TestBed.inject(ConsultaFormService);
    consultaService = TestBed.inject(ConsultaService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const consulta: IConsulta = { id: 30087 };
      const usuario: IUser = { id: 3944 };
      consulta.usuario = usuario;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [usuario];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ consulta });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const consulta: IConsulta = { id: 30087 };
      const usuario: IUser = { id: 3944 };
      consulta.usuario = usuario;

      activatedRoute.data = of({ consulta });
      comp.ngOnInit();

      expect(comp.usersSharedCollection()).toContainEqual(usuario);
      expect(comp.consulta).toEqual(consulta);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IConsulta>();
      const consulta = { id: 14690 };
      vitest.spyOn(consultaFormService, 'getConsulta').mockReturnValue(consulta);
      vitest.spyOn(consultaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ consulta });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(consulta);
      saveSubject.complete();

      // THEN
      expect(consultaFormService.getConsulta).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(consultaService.update).toHaveBeenCalledWith(expect.objectContaining(consulta));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IConsulta>();
      const consulta = { id: 14690 };
      vitest.spyOn(consultaFormService, 'getConsulta').mockReturnValue({ id: null });
      vitest.spyOn(consultaService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ consulta: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(consulta);
      saveSubject.complete();

      // THEN
      expect(consultaFormService.getConsulta).toHaveBeenCalled();
      expect(consultaService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IConsulta>();
      const consulta = { id: 14690 };
      vitest.spyOn(consultaService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ consulta });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(consultaService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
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
