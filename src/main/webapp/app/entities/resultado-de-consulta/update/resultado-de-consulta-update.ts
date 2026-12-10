import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { IConsulta } from 'app/entities/consulta/consulta.model';
import { ConsultaService } from 'app/entities/consulta/service/consulta.service';
import { IFuente } from 'app/entities/fuente/fuente.model';
import { FuenteService } from 'app/entities/fuente/service/fuente.service';
import { IObra } from 'app/entities/obra/obra.model';
import { ObraService } from 'app/entities/obra/service/obra.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IResultadoDeConsulta } from '../resultado-de-consulta.model';
import { ResultadoDeConsultaService } from '../service/resultado-de-consulta.service';

import { ResultadoDeConsultaFormGroup, ResultadoDeConsultaFormService } from './resultado-de-consulta-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-resultado-de-consulta-update',
  templateUrl: './resultado-de-consulta-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class ResultadoDeConsultaUpdate implements OnInit {
  readonly isSaving = signal(false);
  resultadoDeConsulta: IResultadoDeConsulta | null = null;

  consultasSharedCollection = signal<IConsulta[]>([]);
  fuentesSharedCollection = signal<IFuente[]>([]);
  obrasSharedCollection = signal<IObra[]>([]);

  protected resultadoDeConsultaService = inject(ResultadoDeConsultaService);
  protected resultadoDeConsultaFormService = inject(ResultadoDeConsultaFormService);
  protected consultaService = inject(ConsultaService);
  protected fuenteService = inject(FuenteService);
  protected obraService = inject(ObraService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ResultadoDeConsultaFormGroup = this.resultadoDeConsultaFormService.createResultadoDeConsultaFormGroup();

  compareConsulta = (o1: IConsulta | null, o2: IConsulta | null): boolean => this.consultaService.compareConsulta(o1, o2);

  compareFuente = (o1: IFuente | null, o2: IFuente | null): boolean => this.fuenteService.compareFuente(o1, o2);

  compareObra = (o1: IObra | null, o2: IObra | null): boolean => this.obraService.compareObra(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ resultadoDeConsulta }) => {
      this.resultadoDeConsulta = resultadoDeConsulta;
      if (resultadoDeConsulta) {
        this.updateForm(resultadoDeConsulta);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const resultadoDeConsulta = this.resultadoDeConsultaFormService.getResultadoDeConsulta(this.editForm);
    if (resultadoDeConsulta.id === null) {
      this.subscribeToSaveResponse(this.resultadoDeConsultaService.create(resultadoDeConsulta));
    } else {
      this.subscribeToSaveResponse(this.resultadoDeConsultaService.update(resultadoDeConsulta));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IResultadoDeConsulta | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(resultadoDeConsulta: IResultadoDeConsulta): void {
    this.resultadoDeConsulta = resultadoDeConsulta;
    this.resultadoDeConsultaFormService.resetForm(this.editForm, resultadoDeConsulta);

    this.consultasSharedCollection.update(consultas =>
      this.consultaService.addConsultaToCollectionIfMissing<IConsulta>(consultas, resultadoDeConsulta.consulta),
    );
    this.fuentesSharedCollection.update(fuentes =>
      this.fuenteService.addFuenteToCollectionIfMissing<IFuente>(fuentes, resultadoDeConsulta.fuente),
    );
    this.obrasSharedCollection.update(obras => this.obraService.addObraToCollectionIfMissing<IObra>(obras, resultadoDeConsulta.obra));
  }

  protected loadRelationshipsOptions(): void {
    this.consultaService
      .query()
      .pipe(map((res: HttpResponse<IConsulta[]>) => res.body ?? []))
      .pipe(
        map((consultas: IConsulta[]) =>
          this.consultaService.addConsultaToCollectionIfMissing<IConsulta>(consultas, this.resultadoDeConsulta?.consulta),
        ),
      )
      .subscribe((consultas: IConsulta[]) => this.consultasSharedCollection.set(consultas));

    this.fuenteService
      .query()
      .pipe(map((res: HttpResponse<IFuente[]>) => res.body ?? []))
      .pipe(
        map((fuentes: IFuente[]) => this.fuenteService.addFuenteToCollectionIfMissing<IFuente>(fuentes, this.resultadoDeConsulta?.fuente)),
      )
      .subscribe((fuentes: IFuente[]) => this.fuentesSharedCollection.set(fuentes));

    this.obraService
      .query()
      .pipe(map((res: HttpResponse<IObra[]>) => res.body ?? []))
      .pipe(map((obras: IObra[]) => this.obraService.addObraToCollectionIfMissing<IObra>(obras, this.resultadoDeConsulta?.obra)))
      .subscribe((obras: IObra[]) => this.obrasSharedCollection.set(obras));
  }
}
