import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faPencilAlt } from '@fortawesome/free-solid-svg-icons';
import { provideTranslateService } from '@ngx-translate/core';
import { of } from 'rxjs';

import { ResultadoDeConsultaDetail } from './resultado-de-consulta-detail';

describe('ResultadoDeConsulta Management Detail Component', () => {
  let comp: ResultadoDeConsultaDetail;
  let fixture: ComponentFixture<ResultadoDeConsultaDetail>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./resultado-de-consulta-detail').then(m => m.ResultadoDeConsultaDetail),
              resolve: { resultadoDeConsulta: () => of({ id: 22419 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    });
    const library = TestBed.inject(FaIconLibrary);
    library.addIcons(faArrowLeft);
    library.addIcons(faPencilAlt);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ResultadoDeConsultaDetail);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load resultadoDeConsulta on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', ResultadoDeConsultaDetail);

      // THEN
      expect(instance.resultadoDeConsulta()).toEqual(expect.objectContaining({ id: 22419 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      vitest.spyOn(globalThis.history, 'back');
      comp.previousState();
      expect(globalThis.history.back).toHaveBeenCalled();
    });
  });
});
