import { HttpResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbTooltip } from '@ng-bootstrap/ng-bootstrap/tooltip';
import { TranslatePipe } from '@ngx-translate/core';
import { Observable, finalize, map } from 'rxjs';

import { FormatoLectura } from 'app/entities/enumerations/formato-lectura.model';
import { Idioma } from 'app/entities/enumerations/idioma.model';
import { IFuente } from 'app/entities/fuente/fuente.model';
import { FuenteService } from 'app/entities/fuente/service/fuente.service';
import { IObra } from 'app/entities/obra/obra.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IEdicion } from '../edicion.model';
import { EdicionService } from '../service/edicion.service';

import { EdicionFormGroup, EdicionFormService } from './edicion-form.service';
import { ObraService } from 'app/entities/obra/service/obra.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-edicion-update',
  templateUrl: './edicion-update.html',
  imports: [TranslateDirective, TranslatePipe, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbTooltip],
})
export class EdicionUpdate implements OnInit {
  readonly isSaving = signal(false);
  edicion: IEdicion | null = null;
  idiomaValues = Object.keys(Idioma);
  formatoLecturaValues = Object.keys(FormatoLectura);

  obrasSharedCollection = signal<IObra[]>([]);
  fuentesSharedCollection = signal<IFuente[]>([]);

  protected edicionService = inject(EdicionService);
  protected edicionFormService = inject(EdicionFormService);
  protected obraService = inject(ObraService);
  protected fuenteService = inject(FuenteService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: EdicionFormGroup = this.edicionFormService.createEdicionFormGroup();

  compareObra = (o1: IObra | null, o2: IObra | null): boolean => this.obraService.compareObra(o1, o2);

  compareFuente = (o1: IFuente | null, o2: IFuente | null): boolean => this.fuenteService.compareFuente(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ edicion }) => {
      this.edicion = edicion;
      if (edicion) {
        this.updateForm(edicion);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const edicion = this.edicionFormService.getEdicion(this.editForm);
    if (edicion.id === null) {
      this.subscribeToSaveResponse(this.edicionService.create(edicion));
    } else {
      this.subscribeToSaveResponse(this.edicionService.update(edicion));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IEdicion | null>): void {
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

  protected updateForm(edicion: IEdicion): void {
    this.edicion = edicion;
    this.edicionFormService.resetForm(this.editForm, edicion);

    this.obrasSharedCollection.update(obras => this.obraService.addObraToCollectionIfMissing<IObra>(obras, edicion.obra));
    this.fuentesSharedCollection.update(fuentes => this.fuenteService.addFuenteToCollectionIfMissing<IFuente>(fuentes, edicion.fuente));
  }

  protected loadRelationshipsOptions(): void {
    this.obraService
      .query()
      .pipe(map((res: HttpResponse<IObra[]>) => res.body ?? []))
      .pipe(map((obras: IObra[]) => this.obraService.addObraToCollectionIfMissing<IObra>(obras, this.edicion?.obra)))
      .subscribe((obras: IObra[]) => this.obrasSharedCollection.set(obras));

    this.fuenteService
      .query()
      .pipe(map((res: HttpResponse<IFuente[]>) => res.body ?? []))
      .pipe(map((fuentes: IFuente[]) => this.fuenteService.addFuenteToCollectionIfMissing<IFuente>(fuentes, this.edicion?.fuente)))
      .subscribe((fuentes: IFuente[]) => this.fuentesSharedCollection.set(fuentes));
  }
}
